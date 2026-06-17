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

package team.syndicate.integration.processor.impl.paas;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.model.SdkCloud;
import io.maestro3.sdk.v3.model.terraform.template.SdkTemplateType;
import io.maestro3.sdk.v3.request.paas.ListPlatformServicesRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentType;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.paas.PlatformServiceDefinitionInfo;
import team.syndicate.entity.paas.params.ListPlatformServiceDefinitionsParams;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.paas.IPlatformServiceManager;
import team.syndicate.management.service.ITenantService;
import team.syndicate.utils.StringUtils;

import java.util.Comparator;
import java.util.List;

@Component
public class ListPlatformServiceDefinitionsProcessor extends AbstractApiRequestProcessor<ListPlatformServicesRequest, List<PlatformServiceDefinitionInfo>> {
    private final IPlatformServiceManager serviceManager;

    @Autowired
    public ListPlatformServiceDefinitionsProcessor(IPlatformServiceManager serviceManager,
                                                   ITenantService tenantService) {
        super(ListPlatformServicesRequest.class);
        this.serviceManager = serviceManager;
        this.tenantService = tenantService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.LIST_PLATFORM_SERVICES;
    }

    @Override
    protected List<PlatformServiceDefinitionInfo> processRequest(final ListPlatformServicesRequest request, final RequestContext requestContext) {
        BadRequestException.checkUnsupportedParam(request.getFilters(), "filters param is not supported yet");
        final SdkCloud cloud = request.getCloud();
        final String tenantDisplayName = request.getTenantName();
        final SdkTemplateType templateType = request.getTemplateType();
        final String serviceName = request.getServiceName();

        Tenant tenant = null;
        if (StringUtils.isNotBlank(tenantDisplayName)) {
            tenant = requestContext.getTenant(tenantDisplayName, cloud.name());
        }
        final PlatformServiceDeploymentType deploymentType = resolveDeploymentType(templateType);

        final ListPlatformServiceDefinitionsParams params = new ListPlatformServiceDefinitionsParams()
                .withTenant(tenant)
                .withServiceName(serviceName)
                .withDeploymentType(deploymentType);
        return serviceManager.listServiceDefinitions(params).stream()
                .sorted(Comparator.comparing(PlatformServiceDefinitionInfo::name))
                .toList();
    }

    private PlatformServiceDeploymentType resolveDeploymentType(final SdkTemplateType templateType) {
        if (templateType == null) {
            return null;
        }

        if (templateType == SdkTemplateType.TERRAFORM) {
            return PlatformServiceDeploymentType.TERRAFORM;
        }
        throw new BadRequestException(String.format("Only %s template type is supported", SdkTemplateType.TERRAFORM));
    }
}
