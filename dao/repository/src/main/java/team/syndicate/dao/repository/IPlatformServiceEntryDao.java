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

package team.syndicate.dao.repository;

import team.syndicate.entity.db.paas.PlatformServiceEntry;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface IPlatformServiceEntryDao {

    PlatformServiceEntry save(PlatformServiceEntry platformServiceEntry);

    Optional<PlatformServiceEntry> findById(String serviceEntryId);

    Collection<PlatformServiceEntry> findAll();

    Collection<PlatformServiceEntry> find(String regionName, String tenantName, String serviceName, String owner);

    void delete(PlatformServiceEntry serviceEntry);

    Optional<PlatformServiceEntry> findById(String regionName, String tenantName, String cloud,
                                            String serviceEntryId);

    long count(String serviceName);

    void updateServiceEntrySet(String serviceEntryId, Map<String, Object> fieldsToUpdate);

    String concatenateNestedField(String... fields);

    void updateServiceEntryUnset(String serviceEntryId, Collection<String> fieldsToUnset);

    Optional<PlatformServiceEntry> findByAgentServiceEntryId(String agentServiceEntryId);
}
