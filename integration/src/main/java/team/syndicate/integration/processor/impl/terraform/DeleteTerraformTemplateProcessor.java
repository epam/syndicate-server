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
import io.maestro3.sdk.v3.model.terraform.SdkDeleteInfrastructureTemplateResponse;
import io.maestro3.sdk.v3.request.terraform.DeleteTerraformTemplateRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.entity.terraform.TerraformTemplateInfoWrapper;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.service.ITerraformTemplateService;
import team.syndicate.terraform.engine.management.model.DeleteTerraformTemplateResult;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManager;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManagerProvider;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageType;

import java.util.Optional;

@Component
public class DeleteTerraformTemplateProcessor
        extends AbstractTerraformTemplateStorageProcessor<DeleteTerraformTemplateRequest, SdkDeleteInfrastructureTemplateResponse> {

    @Autowired
    public DeleteTerraformTemplateProcessor(ITenantService tenantService,
                                            ITerraformTemplateService templateService,
                                            ITerraformTemplateStorageManagerProvider storageManagerProvider) {
        super(tenantService, DeleteTerraformTemplateRequest.class, templateService, storageManagerProvider);
    }

    @Override
    public ActionType getActionType() {
        return ActionType.DELETE_TERRAFORM_TEMPLATE;
    }

    @Override
    protected SdkDeleteInfrastructureTemplateResponse processRequest(DeleteTerraformTemplateRequest request, RequestContext requestContext) {
        final String cloud = request.getCloud().name();
        final String tenantDisplayName = request.getTenantName();
        final String templateName = request.getTemplateName();

        final Tenant tenant = requestContext.getTenant(tenantDisplayName, cloud, request.isForceDeletion());
        final String tenantName = tenant.getName();
        final Optional<TerraformTemplate> terraformTemplateOptional = templateService.find(tenantName, templateName);
        if (terraformTemplateOptional.isEmpty()) {
            return new SdkDeleteInfrastructureTemplateResponse()
                    .setSuccess(false)
                    .setCause(String.format("Terraform template '%s' in %s cloud %s tenant was not found",
                            templateName, tenant.getCloud(), tenant.getDisplayName()));
        }

        final TerraformTemplate terraformTemplate = terraformTemplateOptional.get();
        final TerraformTemplateStorageType storageType = terraformTemplate.getStorageInfo().getStorageType();
        final ITerraformTemplateStorageManager storageManager = getStorageManager(storageType);
        final TerraformTemplateInfoWrapper templateInfo = new TerraformTemplateInfoWrapper(terraformTemplate);
        final DeleteTerraformTemplateResult deleteTerraformTemplateResult = request.isForceDeletion() ?
                storageManager.forceDeleteTemplate(templateInfo) : storageManager.deleteTemplate(templateInfo);
        return new SdkDeleteInfrastructureTemplateResponse()
                .setSuccess(deleteTerraformTemplateResult.isSuccess())
                .setCause(deleteTerraformTemplateResult.getMessage());
    }
}
