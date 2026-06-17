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
import io.maestro3.sdk.v3.model.SdkCloud;
import io.maestro3.sdk.v3.model.terraform.template.SdkInfrastructureTemplate;
import io.maestro3.sdk.v3.request.terraform.DescribeTerraformTemplateRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.service.ITerraformTemplateService;

import java.util.List;

@Component
public class DescribeTerraformTemplateProcessor
        extends AbstractTerraformRequestProcessor<DescribeTerraformTemplateRequest, List<SdkInfrastructureTemplate>> {

    private final ITerraformTemplateService templateService;

    @Autowired
    public DescribeTerraformTemplateProcessor(ITenantService tenantService,
                                              ITerraformTemplateService terraformTemplateService) {
        super(tenantService, DescribeTerraformTemplateRequest.class);
        this.templateService = terraformTemplateService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.DESCRIBE_TERRAFORM_TEMPLATE;
    }

    @Override
    protected List<SdkInfrastructureTemplate> processRequest(DescribeTerraformTemplateRequest request, RequestContext requestContext) {
        final SdkCloud cloud = request.getCloud();
        final String tenantDisplayName = request.getTenantName();
        final List<String> templateNames = request.getTemplateNames();

        if (cloud == null) {
            throw new BadRequestException("SYSTEM templates are not supported yet"); // todo implement
        }

        Tenant tenant = requestContext.getTenant(tenantDisplayName, cloud.name());
        return templateService.find(tenant.getName(), templateNames).stream()
                .map(Converter.Terraform::convertToSdk)
                .toList();
    }
}
