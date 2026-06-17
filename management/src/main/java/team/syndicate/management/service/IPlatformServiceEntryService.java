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

import team.syndicate.entity.db.paas.PlatformServiceEntry;
import team.syndicate.entity.db.paas.PlatformServiceEntryState;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.management.model.paas.PlatformServiceTask;

import java.util.Collection;
import java.util.Optional;

public interface IPlatformServiceEntryService {
    void save(PlatformServiceEntry platformServiceEntry);

    Optional<PlatformServiceEntry> findById(String serviceEntryId);

    Collection<PlatformServiceEntry> find(Region region, Tenant tenant, String serviceName, String owner);

    Optional<PlatformServiceEntry> findById(Region region, Tenant tenant, String serviceEntryId);

    void delete(PlatformServiceEntry serviceEntry);

    boolean isServiceActivationExist(String serviceName);

    void updateServiceEntryState(PlatformServiceEntry entry, PlatformServiceEntryState newState);

    String addTaskInProgress(PlatformServiceEntry entry, PlatformServiceTask task);

    void removeTask(PlatformServiceEntry entry);

    Optional<PlatformServiceEntry> findByAgentServiceEntryId(String agentServiceEntryId);
}
