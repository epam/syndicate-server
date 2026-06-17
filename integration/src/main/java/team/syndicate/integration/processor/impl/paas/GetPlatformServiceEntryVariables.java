package team.syndicate.integration.processor.impl.paas;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.model.paas.SdkPlatformServiceEntryVariables;
import io.maestro3.sdk.v3.request.paas.DescribePlatformServiceEntryVariables;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentInfo;
import team.syndicate.entity.db.paas.PlatformServiceEntry;
import team.syndicate.entity.db.terraform.TerraformStack;
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.entity.terraform.TerraformStackInfoWrapper;
import team.syndicate.entity.terraform.TerraformTemplateInfoWrapper;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.exception.api.AuthException;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.service.IPlatformServiceEntryService;
import team.syndicate.management.service.ITerraformStackService;
import team.syndicate.management.service.ITerraformTemplateService;
import team.syndicate.terraform.engine.terraform.integration.manager.ITerraformSensitiveVariableManager;
import team.syndicate.terraform.engine.terraform.integration.model.ITerraformStackInfo;
import team.syndicate.terraform.engine.terraform.integration.model.ITerraformTemplateInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;
import team.syndicate.terraform.engine.utils.VariableUtils;
import team.syndicate.utils.CollectionUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 06/04/2026
 */
@Service
public class GetPlatformServiceEntryVariables extends AbstractApiRequestProcessor<DescribePlatformServiceEntryVariables, SdkPlatformServiceEntryVariables> {
    private final IPlatformServiceEntryService platformServiceEntryService;
    protected final ITerraformSensitiveVariableManager sensitiveVariableManager;
    private final ITerraformStackService terraformStackService;
    private final ITerraformTemplateService terraformTemplateService;

    @Autowired
    public GetPlatformServiceEntryVariables(IPlatformServiceEntryService platformServiceEntryService, ITerraformSensitiveVariableManager sensitiveVariableManager, ITerraformStackService terraformStackService, ITerraformTemplateService terraformTemplateService) {
        super(DescribePlatformServiceEntryVariables.class);
        this.platformServiceEntryService = platformServiceEntryService;
        this.sensitiveVariableManager = sensitiveVariableManager;
        this.terraformStackService = terraformStackService;
        this.terraformTemplateService = terraformTemplateService;
    }

    @Override
    protected SdkPlatformServiceEntryVariables processRequest(DescribePlatformServiceEntryVariables request, RequestContext requestContext) {
        String requester = requestContext.getRequester().email();
        boolean returnAllVariables = request.isAll();
        PlatformServiceEntry platformServiceEntry = platformServiceEntryService.findById(request.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Platform service entry", request.getServiceId()));
        String owner = platformServiceEntry.getOwner();
        if (!owner.equalsIgnoreCase(requester)) {
            throw new AuthException("Requester " + requester + " is not the owner of the platform service entry " + request.getServiceId());
        }
        final Map<String, String> providerParams = platformServiceEntry.getDeploymentInfo().getProviderParams();
        final String systemServiceTemplateName = providerParams.get(PlatformServiceDeploymentInfo.Fields.TEMPLATE_NAME);
        final TerraformTemplate serviceTemplate = terraformTemplateService.findSystemTemplateByName(systemServiceTemplateName)
                .orElseThrow(() -> new ResourceNotFoundException("Platform service terraform template", systemServiceTemplateName));
        final TerraformStack serviceEntryStack = terraformStackService.findByServiceEntry(platformServiceEntry)
                .orElseThrow(() -> new IllegalStateException(
                        String.format("Terraform stack for platform service entry %s not found", platformServiceEntry.getServiceEntryId())));
        TerraformStackInfoWrapper stack = new TerraformStackInfoWrapper(serviceEntryStack);
        final Map<String, TerraformUserVariable> variables = gatherVariables(stack);
        if (variables == null || variables.isEmpty()) {
            return new SdkPlatformServiceEntryVariables(request.getServiceId(), Collections.emptyMap());
        }

        final Map<String, Object> collectedVariables = collectVariableValues(stack, new TerraformTemplateInfoWrapper(serviceTemplate), variables);
        filterVariablesIfNeeded(collectedVariables, returnAllVariables);
        return new SdkPlatformServiceEntryVariables(request.getServiceId(), collectedVariables);
    }

    private void filterVariablesIfNeeded(Map<String, Object> collectedVariables, boolean returnAllVariables) {
        if (returnAllVariables) {
            return;
        }
        collectedVariables.entrySet()
                .removeIf(entry ->
                        !VariableUtils.isVariableRelatedToPrefix(entry.getKey(), VariableUtils.EMAIL_VARIABLE_FLAG));
    }

    private Map<String, Object> collectVariableValues(TerraformStackInfoWrapper stack, final ITerraformTemplateInfo template,
                                                      final Map<String, TerraformUserVariable> variables) {
        final boolean containsSecuredVariables = variables.values().stream()
                .anyMatch(TerraformUserVariable::isSecured);
        if (!containsSecuredVariables) {
            return variables.values().stream()
                    .collect(Collectors.toMap(TerraformUserVariable::getName, TerraformUserVariable::getValue));
        }

        final Map<String, Object> secrets = getSecuredValues(template, stack);
        final Map<String, Object> variableValues = HashMap.newHashMap(variables.size());
        for (Map.Entry<String, TerraformUserVariable> entry : variables.entrySet()) {
            final String variableName = entry.getKey();
            final TerraformUserVariable variable = entry.getValue();
            if (!variable.isSecured()) {
                variableValues.put(variableName, variable.getValue());
            } else {
                final Object value = secrets.get(variableName);
                variableValues.put(variableName, value);
            }
        }
        return variableValues;
    }

    protected Map<String, Object> getSecuredValues(final ITerraformTemplateInfo template, final ITerraformStackInfo stack) {
        return sensitiveVariableManager.getStackSecrets(template, stack);
    }


    private Map<String, TerraformUserVariable> gatherVariables(final ITerraformStackInfo stack) {
        final Map<String, TerraformUserVariable> stackVariables = stack.getVariables();
        if (CollectionUtils.isEmpty(stackVariables)) {
            return Collections.emptyMap();
        }

        return Map.copyOf(stackVariables);
    }

    @Override
    public ActionType getActionType() {
        return ActionType.DESCRIBE_PLATFORM_SERVICE_ENTRY_SECRETS;
    }
}
