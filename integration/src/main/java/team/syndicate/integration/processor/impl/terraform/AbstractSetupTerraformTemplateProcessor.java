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

import io.maestro3.sdk.v3.model.terraform.SdkSetupInfrastructureTemplateResponse;
import io.maestro3.sdk.v3.request.terraform.AbstractTerraformTaskRequest;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.entity.terraform.TerraformTemplateInfoWrapper;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.service.ITerraformTemplateService;
import team.syndicate.terraform.engine.management.interfaces.model.ITerraformEngineTemplateInfo;
import team.syndicate.terraform.engine.management.model.CreateOrUpdateTerraformTemplateParams;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManager;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManagerProvider;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageType;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;

import java.util.Map;
import java.util.Optional;

public abstract class AbstractSetupTerraformTemplateProcessor<REQ extends AbstractTerraformTaskRequest>
        extends AbstractTerraformTemplateStorageProcessor<REQ, SdkSetupInfrastructureTemplateResponse> {

    protected AbstractSetupTerraformTemplateProcessor(ITenantService tenantService, Class<REQ> requestClass,
                                                      ITerraformTemplateService terraformTemplateService,
                                                      ITerraformTemplateStorageManagerProvider storageManagerProvider) {
        super(tenantService, requestClass, terraformTemplateService, storageManagerProvider);
    }

    @Override
    protected SdkSetupInfrastructureTemplateResponse processRequest(REQ request, RequestContext requestContext) {
        String cloud = request.getCloud().name();
        String tenantDisplayName = request.getTenantName();
        String templateName = request.getTemplateName();
        String requester = requestContext.getRequester().email();

        Tenant tenant = requestContext.getTenant(tenantDisplayName, cloud);
        String tenantName = tenant.getName();

        TerraformTemplateStorageType storageType = getStorageType(request);
        ITerraformTemplateStorageManager storageManager = getStorageManager(storageType);
        CreateOrUpdateTerraformTemplateParams params = buildTemplateParams(request);

        Optional<TerraformTemplate> templateFromDb = templateService.find(tenantName, templateName);
        ITerraformEngineTemplateInfo templateInfo = templateFromDb.map(
                        template -> storageManager.updateTemplate(new TerraformTemplateInfoWrapper(template), requester, params))
                .orElseGet(() -> storageManager.createTemplate(tenant, requester, params));
        return SdkSetupInfrastructureTemplateResponse.success(templateInfo.getTemplateId());
    }

    protected abstract TerraformTemplateStorageType getStorageType(REQ request);

    protected abstract CreateOrUpdateTerraformTemplateParams buildTemplateParams(REQ request);

    protected CreateOrUpdateTerraformTemplateParams.Builder buildCommonParams(REQ request) {
        final Map<String, TerraformUserVariable> variables = Converter.Terraform.convertRequestVariables(request.getVariables());
        return CreateOrUpdateTerraformTemplateParams.builder()
                .withTemplateName(request.getTemplateName())
                .withDescription(request.getDescription())
                .withMultiStack(request.isMultistack())
                .withVariables(variables)
                .withMetadata(request.getMetadata());
    }
}
