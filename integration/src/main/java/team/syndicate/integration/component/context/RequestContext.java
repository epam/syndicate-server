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

package team.syndicate.integration.component.context;

import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ITenantService;
import team.syndicate.utils.StringUtils;

import java.util.Optional;

public class RequestContext {

    private final Requester requester;
    private final ITenantService tenantService;
    private final IRegionService regionService;

    private Region region;
    private Tenant tenant;

    public RequestContext(Requester requester,
                          IRegionService regionService,
                          ITenantService tenantService) {
        this.requester = requester;
        this.regionService = regionService;
        this.tenantService = tenantService;
    }

    public Requester getRequester() {
        return requester;
    }

    public Optional<Region> computeIfAbsentRegion(String regionName) {
        if (region != null) {
            return Optional.of(region);
        }
        if (StringUtils.isBlank(regionName)) {
            return Optional.empty();
        }

        Optional<Region> result = regionService.findByName(regionName);
        result.ifPresent(value -> region = value);
        return result;
    }

    public Region getRegion(String regionName) {
        return computeIfAbsentRegion(regionName)
                .orElseThrow(() -> ResourceNotFoundException.region(regionName));
    }

    public Optional<Tenant> computeIfAbsentTenant(String tenantDisplayName, Region region) {
        if (tenant != null) {
            return Optional.of(tenant);
        }
        if (StringUtils.isBlank(tenantDisplayName) || region == null) {
            return Optional.empty();
        }

        Optional<Tenant> result = tenantService.findByDisplayNameAndRegionId(tenantDisplayName, region.getCloud(), region.getRegionId());
        result.ifPresent(value -> tenant = value);
        return result;
    }

    public Tenant getTenant(String tenantDisplayName, Region region) {
        return computeIfAbsentTenant(tenantDisplayName, region)
                .orElseThrow(() -> new BadRequestException(
                        String.format("Tenant %s not found or has not region %s activated", tenantDisplayName, region.getName())));
    }

    public Optional<Tenant> computeIfAbsentTenant(String tenantDisplayName, String cloud, boolean includeInactive) {
        if (tenant != null) {
            return Optional.of(tenant);
        }
        if (StringUtils.isBlank(tenantDisplayName) || StringUtils.isBlank(cloud)) {
            return Optional.empty();
        }

        Optional<Tenant> result = tenantService.findByDisplayName(tenantDisplayName, cloud, includeInactive);
        result.ifPresent(value -> tenant = value);
        return result;
    }

    public Tenant getTenant(String tenantDisplayName, String cloud) {
        return computeIfAbsentTenant(tenantDisplayName, cloud, false)
                .orElseThrow(() -> new BadRequestException(
                        String.format("Tenant %s not found or not activated in %s cloud", tenantDisplayName, cloud)));
    }

    public Tenant getTenant(String tenantDisplayName, String cloud, boolean includeInactive) {
        return computeIfAbsentTenant(tenantDisplayName, cloud, includeInactive)
                .orElseThrow(() -> new BadRequestException(
                        String.format("Tenant %s not found or not activated in %s cloud", tenantDisplayName, cloud)));
    }
}
