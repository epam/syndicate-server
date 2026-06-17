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
import io.maestro3.sdk.v3.model.paas.SdkPlatformService;
import io.maestro3.sdk.v3.request.paas.PlatformServiceActionRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentInfo;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentType;
import team.syndicate.entity.paas.params.RegisterPlatformServiceParams;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.paas.IPlatformServiceManager;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RegisterPlatformServiceProcessor extends AbstractApiRequestProcessor<PlatformServiceActionRequest, String> {

    private final IPlatformServiceManager platformServiceManager;

    @Autowired
    public RegisterPlatformServiceProcessor(IPlatformServiceManager platformServiceManager) {
        super(PlatformServiceActionRequest.class);
        this.platformServiceManager = platformServiceManager;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.REGISTER_PLATFORM_SERVICE;
    }

    @Override
    protected String processRequest(PlatformServiceActionRequest request, RequestContext requestContext) {
        final SdkPlatformService platformService = request.getPlatformService();
        final String tenantDisplayName = request.getTenantDisplayName();
        final SdkCloud cloud = request.getCloud();
        final boolean allTenants = request.isAllTenants();

        final RegisterPlatformServiceParams params = new RegisterPlatformServiceParams()
                .withName(platformService.getName())
                .withTitle(platformService.getTitle())
                .withDescription(platformService.getDescription())
                .withDiscoverableUrl(platformService.getDiscoverableUrl())
                .withDeploymentType(PlatformServiceDeploymentType.TERRAFORM)
                .withDeploymentParams(Map.of(PlatformServiceDeploymentInfo.Fields.TEMPLATE_NAME, platformService.getTemplateName(),
                        PlatformServiceDeploymentInfo.Fields.TENANT_DISPLAY_NAME, tenantDisplayName,
                        PlatformServiceDeploymentInfo.Fields.CLOUD, cloud.name()))
                .withProductVersion(platformService.getProductVersion())
                .withCategories(Optional.ofNullable(platformService.getCategories()).map(Set::copyOf).orElse(null))
                .withOperatingSystem(platformService.getOperatingSystem())
                .withDeliveryMethod(platformService.getDeliveryMethod())
                .withSupportedClouds(platformService.getClouds().stream()
                        .map(SdkCloud::name)
                        .collect(Collectors.toUnmodifiableSet()))
                .withTenantDisplayName(tenantDisplayName)
                .withAllTenants(allTenants)
                .withUsage(platformService.getUsage())
                .withSupport(platformService.getSupport());
        return platformServiceManager.registerPlatformService(params);
    }
}
