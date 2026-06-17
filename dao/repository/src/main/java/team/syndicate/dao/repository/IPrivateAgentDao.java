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

import team.syndicate.entity.db.agent.PrivateAgentInfo;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface IPrivateAgentDao {
    PrivateAgentInfo save(PrivateAgentInfo agentInfo);

    Optional<PrivateAgentInfo> findByAgentId(String agentId);

    void update(String agentId, Map<String, Object> fieldsToUpdate);

    boolean isAgentExist(String agentId);

    Collection<PrivateAgentInfo> find(String cloud, String tenantDisplayName,
                                      Collection<String> regionNames);

    Optional<PrivateAgentInfo> find(String cloud, String tenantDisplayName, String regionName);
}
