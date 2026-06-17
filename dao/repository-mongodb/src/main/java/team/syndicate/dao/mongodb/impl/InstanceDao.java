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

package team.syndicate.dao.mongodb.impl;

import com.mongodb.client.result.UpdateResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.CriteriaDefinition;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.IInstanceDao;
import team.syndicate.entity.db.instance.Instance;
import team.syndicate.entity.instance.InstanceSearchCriteria;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.StringUtils;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

@Component
public class InstanceDao extends BaseDao<Instance> implements IInstanceDao {

    @Autowired
    public InstanceDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, Instance.class);
    }

    @Override
    public Optional<Instance> find(final String cloud, final String tenantDisplayName,
                                   final String regionName, final String instanceId) {
        final CriteriaDefinition searchCriteria = Criteria.where(Instance.Fields.CLOUD).is(cloud.toUpperCase())
                .and(Instance.Fields.TENANT_DISPLAY_NAME).is(tenantDisplayName.toUpperCase())
                .and(Instance.Fields.REGION_NAME).is(regionName.toUpperCase())
                .and(Instance.Fields.INSTANCE_ID).is(instanceId);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public boolean updateInstanceUnset(final String instanceId, final Collection<String> fieldsToUpdate) {
        Query query = Query.query(Criteria.where(Instance.Fields.INSTANCE_ID).is(instanceId));
        Update update = new Update();
        fieldsToUpdate.forEach(update::unset);
        UpdateResult updateResult = super.updateFirst(query, update);
        return updateResult.getModifiedCount() == 1;
    }

    @Override
    public boolean updateInstanceSet(final String instanceId, final Map<String, Object> fieldsToUpdate) {
        Query query = Query.query(Criteria.where(Instance.Fields.INSTANCE_ID).is(instanceId));
        Update update = new Update();
        fieldsToUpdate.forEach(update::set);
        UpdateResult updateResult = super.updateFirst(query, update);
        return updateResult.getModifiedCount() == 1;
    }

    @Override
    public boolean delete(final String tenantDisplayName, final String regionName, final String instanceId) {
        final CriteriaDefinition searchCriteria = Criteria.where(Instance.Fields.TENANT_DISPLAY_NAME).is(tenantDisplayName.toUpperCase())
                .and(Instance.Fields.REGION_NAME).is(regionName.toUpperCase())
                .and(Instance.Fields.INSTANCE_ID).is(instanceId);
        return super.removeWithStatus(Query.query(searchCriteria));
    }

    @Override
    public boolean isInstanceExist(final String tenantName, final String instanceId) {
        final CriteriaDefinition searchCriteria = Criteria.where(Instance.Fields.TENANT_NAME).is(tenantName.toUpperCase())
                .and(Instance.Fields.INSTANCE_ID).is(instanceId);
        return super.exists(Query.query(searchCriteria));
    }

    @Override
    public Collection<Instance> find(final String tenantName,
                                     final InstanceSearchCriteria filters,
                                     final Collection<String> includedFields) {
        final Criteria searchCriteria = Criteria.where(Instance.Fields.TENANT_NAME).is(tenantName.toUpperCase());
        if (CollectionUtils.isNotEmpty(filters.getInstanceIds())) {
            searchCriteria.and(Instance.Fields.INSTANCE_ID).in(filters.getInstanceIds());
        }
        if (StringUtils.isNotBlank(filters.getOwner())) {
            searchCriteria.and(Instance.Fields.OWNER).is(filters.getOwner());
        }
        if (CollectionUtils.isNotEmpty(filters.getTags())) {
            filters.getTags().forEach((key, value) -> {
                final String tagKeyField = concatenateNestedField(Instance.Fields.TAGS, key);
                if (StringUtils.isBlank(value)) {
                    searchCriteria.and(tagKeyField).exists(true);
                } else {
                    searchCriteria.and(tagKeyField).is(value);
                }
            });
        }

        Query query = Query.query(searchCriteria);
        if (CollectionUtils.isNotEmpty(includedFields)) {
            query.fields().include(includedFields.toArray(String[]::new));
        }

        return super.find(query);
    }

    @Override
    public void updateInstancesState(final Collection<String> instanceIds, final String newState) {
        final CriteriaDefinition searchCriteria = Criteria.where(Instance.Fields.INSTANCE_ID).in(instanceIds);
        final Update update = Update.update(Instance.Fields.STATE, newState);
        super.updateMulti(Query.query(searchCriteria), update);
    }
}
