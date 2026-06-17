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
import io.maestro3.sdk.v3.request.paas.ListPlatformServiceEntriesRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.paas.PlatformServiceEntryInfo;
import team.syndicate.entity.paas.params.ListPlatformServiceEntriesParams;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.paas.IPlatformServiceManager;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ITenantService;

import java.util.Comparator;
import java.util.List;

@Component
public class ListPlatformServiceEntriesProcessor extends AbstractApiRequestProcessor<ListPlatformServiceEntriesRequest, List<PlatformServiceEntryInfo>> {

    private final IPlatformServiceManager platformServiceManager;

    @Autowired
    public ListPlatformServiceEntriesProcessor(ITenantService tenantService,
                                               IRegionService regionService,
                                               IPlatformServiceManager platformServiceManager) {
        super(ListPlatformServiceEntriesRequest.class);
        this.tenantService = tenantService;
        this.regionService = regionService;
        this.platformServiceManager = platformServiceManager;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.LIST_PLATFORM_SERVICE_ENTRIES;
    }

    @Override
    protected List<PlatformServiceEntryInfo> processRequest(ListPlatformServiceEntriesRequest request, RequestContext requestContext) {
        final Region region = requestContext.getRegion(request.getRegion());
        final Tenant tenant = requestContext.getTenant(request.getTenantName(), region);
        final String owner = request.isAll() ? null : requestContext.getRequester().email();
        final String serviceEntryId = request.getServiceId();
        final String serviceName = request.getServiceName();

        final ListPlatformServiceEntriesParams params = new ListPlatformServiceEntriesParams()
                .withRegion(region)
                .withTenant(tenant)
                .withOwner(owner)
                .withServiceEntryId(serviceEntryId)
                .withServiceName(serviceName);
        return platformServiceManager.listServiceEntries(params).stream()
                .sorted(Comparator.comparing(PlatformServiceEntryInfo::serviceName)
                        .thenComparing(PlatformServiceEntryInfo::serviceId))
                .toList();
    }
}
