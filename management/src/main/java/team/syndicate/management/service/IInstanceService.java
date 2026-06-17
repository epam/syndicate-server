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

import team.syndicate.entity.db.instance.Instance;
import team.syndicate.entity.instance.InstanceSearchCriteria;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface IInstanceService {
    void save(Instance instance);

    void save(Collection<Instance> instances);

    Optional<Instance> findById(String instanceId);

    Optional<Instance> find(String cloud, String tenantDisplayName, String regionName, String instanceId);

    void deleteTags(Instance instance, Collection<String> tagKeysToDelete);

    void updateTags(Instance instance, Map<String, String> newTags);

    void updateState(Collection<String> instanceIds, String newState);

    boolean delete(String tenantDisplayName, String regionName, String instanceId);

    void assertInstanceExists(String tenantName, String instanceId);

    Collection<Instance> find(String tenantName, InstanceSearchCriteria filters);

    Collection<Instance> find(String tenantName,
                              InstanceSearchCriteria filters,
                              Collection<String> includedFields);
}
