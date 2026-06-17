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
import io.maestro3.sdk.v3.model.terraform.template.SdkInfrastructureStack;
import io.maestro3.sdk.v3.model.terraform.template.SdkTemplateType;
import io.maestro3.sdk.v3.request.terraform.DescribeTemplateStackRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.service.ITerraformStackService;

import java.util.List;

@Component
public class DescribeTerraformStackProcessor extends AbstractTerraformRequestProcessor<DescribeTemplateStackRequest, List<SdkInfrastructureStack>> {

    private final ITerraformStackService stackService;

    @Autowired
    public DescribeTerraformStackProcessor(ITenantService tenantService,
                                           ITerraformStackService stackService) {
        super(tenantService, DescribeTemplateStackRequest.class);
        this.stackService = stackService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.DESCRIBE_TERRAFORM_STACK;
    }

    @Override
    protected List<SdkInfrastructureStack> processRequest(DescribeTemplateStackRequest request, RequestContext requestContext) {
        validateRequest(request);

        final String cloud = request.getCloud().name();
        final String tenantDisplayName = request.getTenantName();
        final List<String> stackIds = request.getStacksId();

        final Tenant tenant = requestContext.getTenant(tenantDisplayName, cloud);
        return stackService.findByTenant(tenant.getName(), stackIds).stream()
                .map(Converter.Terraform::convertToSdk)
                .toList();
    }

    private void validateRequest(DescribeTemplateStackRequest request) {
        BadRequestException.checkUnsupportedParam(request.getServiceEntryId(), "serviceEntryId"); // todo implement
        BadRequestException.checkUnsupportedParam(request.getTemplateName(), "templateName"); // todo implement
        BadRequestException.checkEqual(SdkTemplateType.TERRAFORM, request.getType(),
                "Only TERRAFORM template type is supported here. Provided type: " + request.getType());
    }
}
