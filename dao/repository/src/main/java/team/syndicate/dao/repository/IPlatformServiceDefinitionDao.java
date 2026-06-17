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

import team.syndicate.entity.db.paas.PlatformServiceDefinition;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentType;

import java.util.Collection;
import java.util.Optional;

public interface IPlatformServiceDefinitionDao {
    boolean isServiceDefinitionExist(String serviceName);

    PlatformServiceDefinition save(PlatformServiceDefinition serviceDefinition);

    Optional<PlatformServiceDefinition> findByName(String serviceName);

    Optional<PlatformServiceDefinition> findByNameAndTenant(String serviceName,
                                                            String tenantDisplayName,
                                                            String cloud);

    Collection<PlatformServiceDefinition> findByTenant(String tenantDisplayName, String cloud,
                                                       PlatformServiceDeploymentType deploymentType);

    Optional<PlatformServiceDefinition> find(String serviceName,
                                               PlatformServiceDeploymentType deploymentType);

    void delete(PlatformServiceDefinition serviceDefinition);

    Optional<PlatformServiceDefinition> findByNameAndPrivateAgentId(String serviceName, String privateAgentId);
}
