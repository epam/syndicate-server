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
import io.maestro3.sdk.v3.request.paas.DeactivatePlatformServiceRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.paas.params.DeactivatePlatformServiceParams;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.paas.IPlatformServiceManager;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ITenantService;

@Component
public class DeactivatePlatformServiceProcessor extends AbstractApiRequestProcessor<DeactivatePlatformServiceRequest, Void> {

    private final IPlatformServiceManager platformServiceManager;

    @Autowired
    public DeactivatePlatformServiceProcessor(IRegionService regionService,
                                              ITenantService tenantService,
                                              IPlatformServiceManager platformServiceManager) {
        super(DeactivatePlatformServiceRequest.class);
        this.regionService = regionService;
        this.tenantService = tenantService;
        this.platformServiceManager = platformServiceManager;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.DEACTIVATE_PLATFORM_SERVICE;
    }

    @Override
    protected Void processRequest(DeactivatePlatformServiceRequest request, RequestContext requestContext) {
        final String tenantDisplayName = request.getTenantName();
        final String regionName = request.getRegion();
        final String serviceEntryId = request.getServiceId();

        final Region region = requestContext.getRegion(regionName);
        final Tenant tenant = requestContext.getTenant(tenantDisplayName, region);
        final DeactivatePlatformServiceParams params = new DeactivatePlatformServiceParams()
                .withRegion(region)
                .withTenant(tenant)
                .withServiceEntryId(serviceEntryId)
                .withRequester(requestContext.getRequester().email());
        platformServiceManager.deactivateService(params);
        return null;
    }
}
