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

package team.syndicate.management.service;

import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ITenantService {
    Optional<Tenant> findByName(String tenantName);

    Tenant findByDisplayNameOrThrowException(String tenantDisplayName, String cloud);

    Optional<Tenant> findByDisplayName(String tenantDisplayName, String cloud);

    Optional<Tenant> findByDisplayName(String tenantDisplayName, String cloud, boolean includeInactive);

    Optional<Tenant> findByDisplayNameAndRegionId(String tenantDisplayName, String cloud, String regionId);

    Tenant findByDisplayNameAndRegionIdOrThrowException(String tenantDisplayName, String cloud, String regionId);

    void save(Tenant tenant);

    Tenant updateTenantRegions(Tenant tenant, List<Region> newRegions);

    long count(String cloud, String tenantDisplayName);

    Collection<Tenant> list(String cloud, String tenantDisplayName, long skip, int limit);

    Collection<Tenant> list(String cloud, Set<String> tenantDisplayNames, boolean inactive);

    void delete(String tenantName);
}
