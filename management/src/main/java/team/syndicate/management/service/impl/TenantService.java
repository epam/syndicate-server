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

package team.syndicate.management.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.dao.repository.ITenantDao;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.service.ITenantService;
import team.syndicate.utils.Asserts;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class TenantService implements ITenantService {

    private final ITenantDao tenantDao;

    @Autowired
    public TenantService(ITenantDao tenantDao) {
        this.tenantDao = tenantDao;
    }

    @Override
    public Optional<Tenant> findByName(String tenantName) {
        Asserts.notBlank(tenantName, "tenantName");
        return tenantDao.findByName(tenantName, false);
    }

    @Override
    public Tenant findByDisplayNameOrThrowException(final String tenantDisplayName, final String cloud) {
        return findByDisplayName(tenantDisplayName, cloud)
                .orElseThrow(() -> ResourceNotFoundException.tenant(tenantDisplayName));
    }

    @Override
    public Optional<Tenant> findByDisplayName(String tenantDisplayName, String cloud) {
        return findByDisplayName(tenantDisplayName, cloud, false);
    }

    @Override
    public Optional<Tenant> findByDisplayName(String tenantDisplayName, String cloud, boolean includeInactive) {
        Asserts.notBlank(tenantDisplayName, "tenantDisplayName");
        Asserts.notBlank(cloud, "cloud");
        return tenantDao.findByDisplayName(tenantDisplayName, cloud, includeInactive);
    }

    @Override
    public Optional<Tenant> findByDisplayNameAndRegionId(String tenantDisplayName, String cloud, String regionId) {
        Asserts.notBlank(tenantDisplayName, "tenantDisplayName");
        Asserts.notBlank(cloud, "cloud");
        Asserts.notBlank(regionId, "regionId");
        return tenantDao.findByDisplayNameAndRegionId(tenantDisplayName, cloud, regionId, false);
    }

    @Override
    public Tenant findByDisplayNameAndRegionIdOrThrowException(String tenantDisplayName, String cloud, String regionId) {
        return this.findByDisplayNameAndRegionId(tenantDisplayName, cloud, regionId)
                .orElseThrow(() -> ResourceNotFoundException.tenant(tenantDisplayName));
    }

    @Override
    public void save(Tenant tenant) {
        Asserts.notNull(tenant, "tenant");
        tenantDao.save(tenant);
    }

    @Override
    public Tenant updateTenantRegions(Tenant tenant, List<Region> newRegions) {
        Asserts.notNull(tenant, "tenant");

        Map<String, Object> fieldsToUpdate = Map.of(Tenant.Fields.REGIONS, newRegions);
        tenantDao.update(tenant.getTenantId(), fieldsToUpdate);
        return tenant.withRegion(newRegions);
    }

    @Override
    public long count(final String cloud, final String tenantDisplayName) {
        return tenantDao.count(cloud, tenantDisplayName);
    }

    @Override
    public Collection<Tenant> list(final String cloud, final String tenantDisplayName, long skip, int limit) {
        Asserts.notNegative(skip, "skip");
        Asserts.isPositive(limit, "limit");

        return tenantDao.list(cloud, tenantDisplayName, skip, limit);
    }

    @Override
    public Collection<Tenant> list(final String cloud, final Set<String> tenantDisplayNames, final boolean inactive) {
        return tenantDao.list(cloud, tenantDisplayNames, inactive);
    }

    @Override
    public void delete(final String tenantName) {
        Asserts.notBlank(tenantName, "tenantName");
        tenantDao.delete(tenantName);
    }

}
