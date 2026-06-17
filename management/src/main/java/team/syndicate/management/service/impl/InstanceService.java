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
import team.syndicate.dao.repository.IInstanceDao;
import team.syndicate.entity.db.instance.Instance;
import team.syndicate.entity.instance.InstanceSearchCriteria;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.service.IInstanceService;
import team.syndicate.utils.Asserts;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Service
public class InstanceService implements IInstanceService {

    private final IInstanceDao instanceDao;

    @Autowired
    public InstanceService(IInstanceDao instanceDao) {
        this.instanceDao = instanceDao;
    }

    @Override
    public void save(final Instance instance) {
        Asserts.notNull(instance, "instance");
        instanceDao.save(instance);
    }

    @Override
    public void save(Collection<Instance> instances) {
        Asserts.notEmpty(instances, "instances");
        instanceDao.save(instances);
    }

    @Override
    public Optional<Instance> findById(final String instanceId) {
        Asserts.notBlank(instanceId, "instanceId");
        return instanceDao.findById(instanceId);
    }

    @Override
    public Optional<Instance> find(final String cloud, final String tenantDisplayName,
                                   final String regionName, final String instanceId) {
        Asserts.notBlank(cloud, "cloud");
        Asserts.notBlank(tenantDisplayName, "tenantDisplayName");
        Asserts.notBlank(regionName, "regionName");
        Asserts.notBlank(instanceId, "instanceId");

        return instanceDao.find(cloud, tenantDisplayName, regionName, instanceId);
    }

    @Override
    public void deleteTags(final Instance instance, final Collection<String> tagKeysToDelete) {
        Asserts.notNull(instance, "instance");
        Asserts.notEmpty(tagKeysToDelete, "tagKeysToDelete");

        final Collection<String> fieldsToUnset = tagKeysToDelete.stream()
                .map(tagKey -> instanceDao.concatenateNestedField(Instance.Fields.TAGS, tagKey))
                .toList();
        instanceDao.updateInstanceUnset(instance.getInstanceId(), fieldsToUnset);
        instance.getTags().keySet().removeAll(tagKeysToDelete);
    }

    @Override
    public void updateTags(final Instance instance, final Map<String, String> newTags) {
        Asserts.notNull(instance, "instance");
        Asserts.notEmpty(newTags, "tagKeysToDelete");

        instanceDao.updateInstanceSet(instance.getInstanceId(), Collections.singletonMap(Instance.Fields.TAGS, newTags));
    }

    @Override
    public void updateState(final Collection<String> instanceIds, final String newState) {
        Asserts.notEmpty(instanceIds, "instanceId");
        Asserts.notBlank(newState, "newState");
        instanceDao.updateInstancesState(instanceIds, newState);
    }

    @Override
    public boolean delete(final String tenantDisplayName, final String regionName, final String instanceId) {
        Asserts.notBlank(tenantDisplayName, "tenantDisplayName");
        Asserts.notBlank(regionName, "regionName");
        Asserts.notBlank(instanceId, "instanceId");

        return instanceDao.delete(tenantDisplayName, regionName, instanceId);
    }

    @Override
    public void assertInstanceExists(final String tenantName, final String instanceId) {
        Asserts.notBlank(tenantName, "tenantName");
        Asserts.notBlank(instanceId, "instanceId");
        final boolean instanceExists = instanceDao.isInstanceExist(tenantName, instanceId);
        if (!instanceExists) {
            throw new ResourceNotFoundException("Instance", instanceId);
        }
    }

    @Override
    public Collection<Instance> find(final String tenantName, final InstanceSearchCriteria filters) {
        Asserts.notBlank(tenantName, "tenantName");
        Asserts.notNull(filters, "filters");
        return instanceDao.find(tenantName, filters, null);
    }

    @Override
    public Collection<Instance> find(final String tenantName,
                                     final InstanceSearchCriteria filters,
                                     final Collection<String> includedFields) {
        Asserts.notBlank(tenantName, "tenantName");
        Asserts.notNull(filters, "filters");
        Asserts.notEmpty(includedFields, "includedFields");
        return instanceDao.find(tenantName, filters, includedFields);
    }
}
