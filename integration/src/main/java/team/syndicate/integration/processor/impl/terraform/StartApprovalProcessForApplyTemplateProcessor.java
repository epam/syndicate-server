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

package team.syndicate.integration.processor.impl.terraform;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.request.terraform.StartApproveProcessForApplyTemplateRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.entity.terraform.TerraformTemplateInfoWrapper;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.service.ITerraformTemplateService;
import team.syndicate.management.terraform.variable.ITerraformVariableGenerationHandler;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManager;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManagerProvider;
import team.syndicate.terraform.engine.terraform.integration.MetadataContextExtension;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageType;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;

import java.util.Map;

@Component
public class StartApprovalProcessForApplyTemplateProcessor
        extends AbstractTerraformTemplateStorageProcessor<StartApproveProcessForApplyTemplateRequest, Void> {

    private final ITerraformVariableGenerationHandler variableGenerationHandler;

    @Autowired
    public StartApprovalProcessForApplyTemplateProcessor(ITenantService tenantService,
                                                         ITerraformTemplateService templateService,
                                                         ITerraformTemplateStorageManagerProvider storageManagerProvider,
                                                         ITerraformVariableGenerationHandler variableGenerationHandler) {
        super(tenantService, StartApproveProcessForApplyTemplateRequest.class, templateService, storageManagerProvider);
        this.variableGenerationHandler = variableGenerationHandler;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.START_APPROVAL_PROCESS_FOR_APPLY_TEMPLATE;
    }

    @Override
    protected Void processRequest(StartApproveProcessForApplyTemplateRequest request, RequestContext requestContext) {
        final String cloud = request.getCloud().name();
        final String tenantDisplayName = request.getTenantName();
        final String templateName = request.getTemplateName();

        final Tenant tenant = requestContext.getTenant(tenantDisplayName, cloud);
        final TerraformTemplate template = getTemplate(tenant.getName(), templateName);

        final TerraformTemplateStorageType storageType = template.getStorageInfo().getStorageType();
        final ITerraformTemplateStorageManager storageManager = getStorageManager(storageType);
        final Map<String, TerraformUserVariable> variables = super.collectVariables(variableGenerationHandler, request, template, requestContext);
        storageManager.applyTemplate(tenant, new TerraformTemplateInfoWrapper(template), request.getStackId(),
                requestContext.getRequester().email(), variables,
                new MetadataContextExtension().withTenantName(tenant.getName()).withMetadata(request.getMetadata()));
        return null;
    }
}
