/*
 * Copyright 2026 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package team.syndicate.management.paas.deployment.impl;

import io.maestro3.sdk.v3.model.SdkCloud;
import io.maestro3.sdk.v3.request.backup.BackupRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.agent.IPrivateAgentConnectionSource;
import team.syndicate.entity.db.paas.PlatformServiceDefinition;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentInfo;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentType;
import team.syndicate.entity.db.paas.PlatformServiceEntry;
import team.syndicate.entity.db.paas.PlatformServiceEntryState;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.db.terraform.TerraformStack;
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.entity.paas.PlatformServiceDefinitionInfo;
import team.syndicate.entity.paas.PlatformServiceEntryInfo;
import team.syndicate.entity.terraform.TerraformStackInfoWrapper;
import team.syndicate.entity.terraform.TerraformTemplateInfoWrapper;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.ConcurrentActionException;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.exception.api.ServerException;
import team.syndicate.management.model.paas.PlatformServiceTask;
import team.syndicate.management.model.paas.PlatformServiceVariable;
import team.syndicate.management.paas.deployment.IPlatformServiceTerraformDeploymentManager;
import team.syndicate.management.service.IPlatformServiceDefinitionService;
import team.syndicate.management.service.IPlatformServiceEntryService;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.service.ITerraformStackService;
import team.syndicate.management.service.ITerraformTemplateService;
import team.syndicate.management.terraform.integration.context.PaasTerraformPipeLineContextExtension;
import team.syndicate.management.terraform.variable.ITerraformVariableGenerationHandler;
import team.syndicate.terraform.engine.management.interfaces.service.ITerraformStateFileResourceParser;
import team.syndicate.terraform.engine.management.paas.IPlatformServiceSensitiveVariableManager;
import team.syndicate.terraform.engine.management.paas.IPlatformServiceTerraformTemplateStorageManager;
import team.syndicate.terraform.engine.management.resource.ITerraformStateFileDataExtractor;
import team.syndicate.terraform.engine.terraform.integration.IContextExtension;
import team.syndicate.terraform.engine.terraform.integration.TerraformPipeLineContext;
import team.syndicate.terraform.engine.terraform.integration.manager.ITerraformPipeLineResultObserver;
import team.syndicate.terraform.engine.terraform.integration.model.TemplateStatus;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageType;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateVariable;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;
import team.syndicate.terraform.engine.terraform.variable.prefix.IInputFilterVariablePrefixHandler;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
public class PlatformServiceTerraformDeploymentManager extends AbstractPlatformServiceSupportVariableGenerationManager
        implements IPlatformServiceTerraformDeploymentManager {

    private static final Logger LOG = LoggerFactory.getLogger(PlatformServiceTerraformDeploymentManager.class);

    private final ITenantService tenantService;
    private final ITerraformTemplateService terraformTemplateService;
    private final ITerraformStackService terraformStackService;
    private final IPlatformServiceTerraformTemplateStorageManager paasStorageManager;
    private final IPlatformServiceEntryService entryService;
    private final IPlatformServiceDefinitionService definitionService;
    private final IPlatformServiceSensitiveVariableManager sensitiveVariableManager;
    private final ITerraformStateFileDataExtractor stateFileDataExtractor;
    private final ITerraformStateFileResourceParser<Collection<String>> stateFileInstanceIdParser;

    @Autowired
    public PlatformServiceTerraformDeploymentManager(ITenantService tenantService,
                                                     ITerraformTemplateService terraformTemplateService,
                                                     ITerraformStackService terraformStackService,
                                                     IPlatformServiceTerraformTemplateStorageManager paasStorageManager,
                                                     IPlatformServiceEntryService entryService,
                                                     IPlatformServiceDefinitionService definitionService,
                                                     IPlatformServiceSensitiveVariableManager sensitiveVariableManager,
                                                     ITerraformVariableGenerationHandler variableGenerationHandler,
                                                     List<IInputFilterVariablePrefixHandler> inputFilterHandlers,
                                                     ITerraformStateFileDataExtractor stateFileDataExtractor,
                                                     ITerraformStateFileResourceParser<Collection<String>> stateFileInstanceIdParser) {
        super(variableGenerationHandler, inputFilterHandlers);
        this.tenantService = tenantService;
        this.terraformTemplateService = terraformTemplateService;
        this.terraformStackService = terraformStackService;
        this.paasStorageManager = paasStorageManager;
        this.entryService = entryService;
        this.definitionService = definitionService;
        this.sensitiveVariableManager = sensitiveVariableManager;
        this.stateFileDataExtractor = stateFileDataExtractor;
        this.stateFileInstanceIdParser = stateFileInstanceIdParser;
    }

    @Override
    public PlatformServiceDeploymentInfo handleServiceRegistration(final String serviceName, final Map<String, String> deploymentParams) {
        final String tenantDisplayName = deploymentParams.get(PlatformServiceDeploymentInfo.Fields.TENANT_DISPLAY_NAME);
        final String cloud = deploymentParams.get(PlatformServiceDeploymentInfo.Fields.CLOUD);
        final String templateName = deploymentParams.get(PlatformServiceDeploymentInfo.Fields.TEMPLATE_NAME);

        final Tenant tenant = tenantService.findByDisplayNameOrThrowException(tenantDisplayName, cloud);
        final TerraformTemplate terraformTemplate = terraformTemplateService.find(tenant.getName(), templateName)
                .orElseThrow(() -> new ResourceNotFoundException("Terraform template", templateName));
        validateTemplateStatus(terraformTemplate);

        final TerraformTemplateInfoWrapper templateInfo = new TerraformTemplateInfoWrapper(terraformTemplate);
        paasStorageManager.copyTemplateAsPaasBase(templateInfo, serviceName);
        final TerraformTemplate systemPaasTemplate = new TerraformTemplate()
                .withName(terraformTemplate.getName())
                .withDescription(terraformTemplate.getDescription())
                .withStatus(TemplateStatus.VALID)
                .withFormat(terraformTemplate.getFormat())
                .withOwner(terraformTemplate.getOwner())
                .withMultiStack(true)
                .withProviders(terraformTemplate.getProviders())
                .withTemplateVariables(terraformTemplate.getTemplateVariables())
                .withVariables(terraformTemplate.getVariables())
                .withStorageInfo(new TerraformTemplateStorageInfo().withStorageType(TerraformTemplateStorageType.INTERNAL_STORAGE))
                .withSystem(true);
        sensitiveVariableManager.copySecrets(templateInfo, systemPaasTemplate.getTemplateId());
        terraformTemplateService.save(systemPaasTemplate);

        return new PlatformServiceDeploymentInfo()
                .withProviderType(PlatformServiceDeploymentType.TERRAFORM)
                .withProviderParams(Map.of(PlatformServiceDeploymentInfo.Fields.TEMPLATE_NAME, terraformTemplate.getName()));
    }

    private void validateTemplateStatus(final TerraformTemplate terraformTemplate) {
        final TemplateStatus templateStatus = terraformTemplate.getStatus();
        if (!templateStatus.isPaasRegistrationAllowed()) {
            throw new BadRequestException(String.format("Terraform template '%s' has invalid status: '%s'",
                    terraformTemplate.getName(), templateStatus));
        }
    }

    @Override
    public String buildRegistrationMessage(final PlatformServiceDefinition platformServiceDefinition) {
        return String.format("Platform service %s successfully registered with base template: %s",
                platformServiceDefinition.getName(), platformServiceDefinition.getServiceDeploymentInfo().getProviderParams().get(PlatformServiceDeploymentInfo.Fields.TEMPLATE_NAME));
    }

    @Override
    public PlatformServiceEntry handleServiceActivation(final Tenant tenant, final Region region,
                                                        final Map<String, String> providerParams,
                                                        final Map<String, TerraformUserVariable> userVariables,
                                                        final String requester, final String serviceName) {
        final String systemPaasTemplateName = providerParams.get(PlatformServiceDeploymentInfo.Fields.TEMPLATE_NAME);
        final TerraformTemplate paasTemplate = terraformTemplateService.findSystemTemplateByName(systemPaasTemplateName)
                .orElseThrow(() -> new ResourceNotFoundException("PaaS template", systemPaasTemplateName));

        final PlatformServiceEntry serviceEntry = new PlatformServiceEntry()
                .withServiceName(serviceName)
                .withDeploymentInfo(new PlatformServiceDeploymentInfo()
                        .withProviderType(PlatformServiceDeploymentType.TERRAFORM)
                        .withProviderParams(providerParams))
                .withCloud(tenant.getCloud())
                .withTenantName(tenant.getName())
                .withTenantDisplayName(tenant.getDisplayName())
                .withRegionName(region.getName())
//                                .withServiceUrl()
                .withOwner(requester)
                .withState(PlatformServiceEntryState.UNKNOWN);

        final String taskId = entryService.addTaskInProgress(serviceEntry, PlatformServiceTask.ACTIVATION);
        final IContextExtension contextExtension = new PaasTerraformPipeLineContextExtension(serviceName, serviceEntry.getServiceEntryId(), taskId, region.getName());
        try {
            paasStorageManager.applyPaasTemplate(tenant, new TerraformTemplateInfoWrapper(paasTemplate), requester, userVariables, contextExtension);
        } catch (Exception e) {
            entryService.removeTask(serviceEntry);
            throw e;
        }
        return serviceEntry;
    }

    @Override
    public PlatformServiceEntryInfo convertEntryInfo(final PlatformServiceEntry platformServiceEntry) {
        final Map<String, String> providerParams = platformServiceEntry.getDeploymentInfo().getProviderParams();
        final String templateName = providerParams.get(PlatformServiceDeploymentInfo.Fields.TEMPLATE_NAME);
        return new PlatformServiceEntryInfo(platformServiceEntry.getServiceName(), platformServiceEntry.getServiceEntryId(),
                platformServiceEntry.getState(), templateName, platformServiceEntry.getServiceUrl());
    }

    @Override
    public Collection<PlatformServiceVariable> getDeclaredServiceVariables(final Map<String, String> providerParams) {
        final String systemServiceTemplateName = providerParams.get(PlatformServiceDeploymentInfo.Fields.TEMPLATE_NAME);
        final TerraformTemplate paasTemplate = terraformTemplateService.findSystemTemplateByName(systemServiceTemplateName)
                .orElseThrow(() -> new ResourceNotFoundException("Platform service terraform template", systemServiceTemplateName));
        return gatherServiceVariables(paasTemplate);
    }

    private Collection<PlatformServiceVariable> gatherServiceVariables(final TerraformTemplate paasTemplate) {
        final Map<String, TerraformTemplateVariable> templateVariables = paasTemplate.getTemplateVariables();
        if (CollectionUtils.isEmpty(templateVariables)) {
            return Collections.emptyList();
        }
        final Map<String, TerraformUserVariable> predefinedVariables = paasTemplate.getVariables();
        final TerraformTemplateInfoWrapper templateInfoWrapper = new TerraformTemplateInfoWrapper(paasTemplate);
        final Map<String, Object> templateSecrets = sensitiveVariableManager.getTemplateSecrets(templateInfoWrapper);
        final Map<String, Object> predefinedSecrets = sensitiveVariableManager.getPredefinedSecrets(templateInfoWrapper);

        final Collection<PlatformServiceVariable> result = new ArrayList<>(templateVariables.size());
        for (TerraformTemplateVariable templateVariable : templateVariables.values()) {
            final String variableName = templateVariable.getName();
            final Object defaultValue = templateVariable.isSecured() ? templateSecrets.get(variableName) : templateVariable.getDefaultValue();
            final Object value = Optional.ofNullable(predefinedVariables.get(variableName))
                    .map(predefinedVariable -> predefinedVariable.isSecured() ? predefinedSecrets.get(variableName) : predefinedVariable.getValue())
                    .orElse(null);
            final PlatformServiceVariable platformServiceVariable = new PlatformServiceVariable(variableName,
                    Converter.Terraform.convertToSdk(templateVariable.getType()), defaultValue, value,
                    templateVariable.getDescription(), templateVariable.isSensitive());
            result.add(platformServiceVariable);
        }
        return result;
    }

    @Override
    public Collection<PlatformServiceEntryInfo> getServiceEntryInfos(final Collection<PlatformServiceEntry> serviceEntries) {
        return serviceEntries.stream()
                .map(this::buildServiceEntryInfo)
                .toList();
    }

    private PlatformServiceEntryInfo buildServiceEntryInfo(final PlatformServiceEntry serviceEntry) {
        Map<String, String> providerParams = serviceEntry.getDeploymentInfo().getProviderParams();
        final String templateName = providerParams.get(PlatformServiceDeploymentInfo.Fields.TEMPLATE_NAME);
        return new PlatformServiceEntryInfo(serviceEntry.getServiceName(), serviceEntry.getServiceEntryId(),
                serviceEntry.getState(), templateName, serviceEntry.getServiceUrl());
    }

    @Override
    public Collection<PlatformServiceDefinitionInfo> getServiceDefinitionInfos(final Collection<PlatformServiceDefinition> serviceDefinitions) {
        return serviceDefinitions.stream()
                .map(definition -> new PlatformServiceDefinitionInfo(definition.getName(), definition.getProductVersion(),
                        definition.getSupportedClouds(), definition.getCategories(), null, PlatformServiceDeploymentType.TERRAFORM.name()))
                .toList();
    }

    @Override
    public void deactivateService(final PlatformServiceEntry serviceEntry, final String requester) {
        assertActionAllowed(serviceEntry);
        final Map<String, String> providerParams = serviceEntry.getDeploymentInfo().getProviderParams();
        final String systemServiceTemplateName = providerParams.get(PlatformServiceDeploymentInfo.Fields.TEMPLATE_NAME);
        final TerraformTemplate serviceTemplate = terraformTemplateService.findSystemTemplateByName(systemServiceTemplateName)
                .orElseThrow(() -> new ResourceNotFoundException("Platform service terraform template", systemServiceTemplateName));
        final TerraformStack serviceEntryStack = terraformStackService.findByServiceEntry(serviceEntry)
                .orElseThrow(() -> new IllegalStateException(
                        String.format("Terraform stack for platform service entry %s not found", serviceEntry.getServiceEntryId())));
        final Tenant tenant = tenantService.findByDisplayNameOrThrowException(serviceEntry.getTenantDisplayName(), serviceEntry.getCloud());

        final String taskId = entryService.addTaskInProgress(serviceEntry, PlatformServiceTask.DEACTIVATION);
        final IContextExtension contextExtension = new PaasTerraformPipeLineContextExtension(
                serviceEntry.getServiceName(), serviceEntryStack.getServiceEntryId(), taskId, serviceEntry.getRegionName());
        try {
            paasStorageManager.destroyPaasTemplateStack(tenant, new TerraformTemplateInfoWrapper(serviceTemplate),
                    new TerraformStackInfoWrapper(serviceEntryStack), requester, contextExtension);
        } catch (Exception e) {
            entryService.removeTask(serviceEntry);
            throw e;
        }
    }

    @Override
    public void unregisterService(final PlatformServiceDefinition serviceDefinition,
                                  final boolean serviceEntryExists) {
        final String serviceName = serviceDefinition.getName();
        final Map<String, String> providerParams = serviceDefinition.getServiceDeploymentInfo().getProviderParams();
        final String systemServiceTemplateName = providerParams.get(PlatformServiceDeploymentInfo.Fields.TEMPLATE_NAME);
        final Optional<TerraformTemplate> serviceTemplate = terraformTemplateService.findSystemTemplateByName(systemServiceTemplateName);
        if (serviceTemplate.isEmpty()) {
            LOG.warn("System terraform template {} for platform service {} not found", systemServiceTemplateName, serviceName);
            return;
        }
        final TerraformTemplateInfoWrapper templateInfo = new TerraformTemplateInfoWrapper(serviceTemplate.get());
        paasStorageManager.deletePaasTemplateBase(templateInfo, serviceName);
        LOG.info("Base {} service template was deleted from internal storage", serviceName);
        sensitiveVariableManager.deleteSecrets(templateInfo);
        LOG.info("Base {} service template's secrets were deleted", serviceName);
        if (!serviceEntryExists) {
            terraformTemplateService.delete(serviceTemplate.get().getTemplateId());
            LOG.info("System template for {} service was deleted", serviceName);
        } else {
            LOG.info("There are {} service activations, system template will be deleted after their deactivation", serviceName);
        }
    }

    @Override
    public IPrivateAgentConnectionSource choosePrivateAgent(PlatformServiceEntry serviceEntry, Region region) {
        return region;
    }

    @Override
    public BackupRequest buildBackupRequest(final PlatformServiceEntry serviceEntry, final String backupServer) {
        assertActionAllowed(serviceEntry);
        final List<String> instanceIds = getServiceInstanceIds(serviceEntry).stream().toList();
        return BackupRequest.builder()
                .withCloud(SdkCloud.fromValue(serviceEntry.getCloud()))
                .withRegion(serviceEntry.getRegionName())
                .withTenantName(serviceEntry.getTenantDisplayName())
                .withInstances(instanceIds)
                .withBackupServer(backupServer)
                .build();
    }

    private Collection<String> getServiceInstanceIds(final PlatformServiceEntry serviceEntry) {
        final Map<String, String> providerParams = serviceEntry.getDeploymentInfo().getProviderParams();
        final String systemServiceTemplateName = providerParams.get(PlatformServiceDeploymentInfo.Fields.TEMPLATE_NAME);
        final TerraformTemplate serviceTemplate = terraformTemplateService.findSystemTemplateByName(systemServiceTemplateName)
                .orElseThrow(() -> new ResourceNotFoundException("Platform service terraform template", systemServiceTemplateName));
        final TerraformStack serviceEntryStack = terraformStackService.findByServiceEntry(serviceEntry)
                .orElseThrow(() -> new IllegalStateException(
                        String.format("Terraform stack for platform service entry %s not found", serviceEntry.getServiceEntryId())));
        final PaasTerraformPipeLineContextExtension contextExtension = new PaasTerraformPipeLineContextExtension(
                serviceEntry.getServiceName(), serviceEntry.getServiceEntryId(), null, serviceEntry.getRegionName());
        final TerraformPipeLineContext context = new TerraformPipeLineContext(serviceEntry.getTenantName(),
                new TerraformTemplateInfoWrapper(serviceTemplate), new TerraformStackInfoWrapper(serviceEntryStack), contextExtension);
        try {
            return stateFileDataExtractor.extract(context, stateFileInstanceIdParser);
        } catch (Exception e) {
            final String message = "Failed to obtain platform service instances data";
            LOG.error(message, e);
            throw new ServerException(message);
        }
    }

    @Override
    public PlatformServiceDeploymentType getDeploymentType() {
        return PlatformServiceDeploymentType.TERRAFORM;
    }

    @Override
    public void processTerraformPipeLineResult(final PlatformServiceEntry serviceEntry,
                                               final PaasTerraformPipeLineContextExtension contextExtension,
                                               final ITerraformPipeLineResultObserver.PipeLineStatus status) {
        final Map<String, String> providerParams = serviceEntry.getDeploymentInfo().getProviderParams();
        final String taskId = providerParams.get(PlatformServiceDeploymentInfo.Fields.TASK_ID);
        if (!Objects.equals(taskId, contextExtension.taskId())) {
            LOG.error("Got execution result for unregistered task: {}", contextExtension.taskId());
            return;
        }

        final String taskName = providerParams.get(PlatformServiceDeploymentInfo.Fields.TASK_NAME);
        final PlatformServiceTask serviceTask = PlatformServiceTask.valueOf(taskName);
        LOG.info("Got execution result for task {ID: {}, name: {}} for service {}: {}", taskId, taskName, serviceEntry.getServiceEntryId(), status);
        try {
            switch (serviceTask) {
                case ACTIVATION -> processServiceActivationCompletion(serviceEntry, status);
                case DEACTIVATION -> processServiceDeactivationCompletion(serviceEntry, status);
                default -> LOG.warn("No handling for {} service task found", serviceTask);
            }
        } finally {
            entryService.removeTask(serviceEntry);
        }
    }

    private void processServiceActivationCompletion(final PlatformServiceEntry serviceEntry,
                                                    final ITerraformPipeLineResultObserver.PipeLineStatus status) {
        final PlatformServiceEntryState entryState = switch (status) {
            case SUCCESS -> PlatformServiceEntryState.INITIALIZED;
            case FAILURE, ERROR -> PlatformServiceEntryState.ERROR;
        };
        entryService.updateServiceEntryState(serviceEntry, entryState);
    }

    private void processServiceDeactivationCompletion(final PlatformServiceEntry serviceEntry,
                                                      final ITerraformPipeLineResultObserver.PipeLineStatus status) {
        if (status != ITerraformPipeLineResultObserver.PipeLineStatus.SUCCESS) {
            entryService.updateServiceEntryState(serviceEntry, PlatformServiceEntryState.ERROR);
            return;
        }

        entryService.delete(serviceEntry);

        final String serviceName = serviceEntry.getServiceName();
        final boolean serviceExists = definitionService.isServiceExist(serviceName);
        if (serviceExists) {
            return;
        }
        final boolean serviceActivationExists = entryService.isServiceActivationExist(serviceName);
        if (serviceActivationExists) {
            return;
        }

        final Map<String, String> providerParams = serviceEntry.getDeploymentInfo().getProviderParams();
        final String systemServiceTemplateName = providerParams.get(PlatformServiceDeploymentInfo.Fields.TEMPLATE_NAME);
        terraformTemplateService.findSystemTemplateByName(systemServiceTemplateName)
                .map(TerraformTemplate::getTemplateId)
                .ifPresent(systemTemplateId -> {
                    terraformTemplateService.delete(systemTemplateId);
                    LOG.info("System template for {} service was deleted", serviceName);
                });
    }

    private void assertActionAllowed(final PlatformServiceEntry entry) {
        final Map<String, String> providerParams = entry.getDeploymentInfo().getProviderParams();
        final String currentTask = providerParams.get(PlatformServiceDeploymentInfo.Fields.TASK_NAME);
        if (StringUtils.isNotBlank(currentTask)) {
            throw new ConcurrentActionException(String.format("Platform service entry %s is under %s task. Please wait for the current task to complete",
                    entry.getServiceEntryId(), currentTask.toLowerCase()));
        }
    }
}
