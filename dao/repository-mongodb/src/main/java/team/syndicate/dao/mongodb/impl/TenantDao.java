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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.CriteriaDefinition;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.ITenantDao;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.StringUtils;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
public class TenantDao extends BaseDao<Tenant> implements ITenantDao {

    @Autowired
    public TenantDao(@Qualifier("cdmMongoTemplate") MongoTemplate mongoTemplate) {
        super(mongoTemplate, Tenant.class);
    }

    @Override
    public Optional<Tenant> findByName(String tenantName, boolean includeInactive) {
        Criteria searchCriteria = Criteria.where(Tenant.Fields.NAME).is(tenantName.toUpperCase());
        if (!includeInactive) {
            searchCriteria.and(Tenant.Fields.ACTIVE).is(true);
        }
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public Optional<Tenant> findByDisplayName(String tenantDisplayName, String cloud, boolean includeInactive) {
        Criteria searchCriteria = Criteria.where(Tenant.Fields.DISPLAY_NAME_LOWER_CASE).is(tenantDisplayName.toLowerCase())
                .and(Tenant.Fields.CLOUD).is(cloud.toUpperCase());
        if (!includeInactive) {
            searchCriteria.and(Tenant.Fields.ACTIVE).is(true);
        }
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public Optional<Tenant> findByDisplayNameAndRegionId(String tenantDisplayName, String cloud, String regionId,
                                                         boolean includeInactive) {
        Criteria searchCriteria = Criteria.where(Tenant.Fields.DISPLAY_NAME).is(tenantDisplayName.toUpperCase())
                .and(Tenant.Fields.CLOUD).is(cloud.toUpperCase())
                .and(concatenateNestedField(Tenant.Fields.REGIONS, Region.Fields.REGION_ID)).is(regionId);
        if (!includeInactive) {
            searchCriteria.and(Tenant.Fields.ACTIVE).is(true);
        }
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public void update(String tenantId, Map<String, Object> fieldsToUpdate) {
        Query query = Query.query(Criteria.where(Tenant.Fields.TENANT_ID).is(tenantId));
        Update update = new Update();
        fieldsToUpdate.forEach(update::set);
        super.updateFirst(query, update);
    }

    @Override
    public long count(final String cloud, final String tenantDisplayName) {
        final Criteria searchCriteria = buildCloudAndDisplayNameCriteria(cloud, tenantDisplayName);
        return super.count(Query.query(searchCriteria));
    }

    @Override
    public Collection<Tenant> list(final String cloud, final String tenantDisplayName, long skip, int limit) {
        final Criteria searchCriteria = buildCloudAndDisplayNameCriteria(cloud, tenantDisplayName);
        return super.find(Query.query(searchCriteria).skip(skip).limit(limit));
    }

    @Override
    public Collection<Tenant> list(final String cloud, final Set<String> tenantDisplayNames, boolean inactive) {
        final Criteria searchCriteria = new Criteria(Tenant.Fields.ACTIVE);
        if (inactive) {
            searchCriteria.ne(true);
        } else {
            searchCriteria.is(true);
        }
        if (StringUtils.isNotBlank(cloud)) {
            searchCriteria.and(Tenant.Fields.CLOUD).is(cloud.toUpperCase());
        }
        if (CollectionUtils.isNotEmpty(tenantDisplayNames)) {
            searchCriteria.and(Tenant.Fields.DISPLAY_NAME).in(tenantDisplayNames.stream().map(String::toUpperCase).toList());
        }
        return super.find(Query.query(searchCriteria));
    }

    private Criteria buildCloudAndDisplayNameCriteria(final String cloud, final String tenantDisplayName) {
        final Criteria searchCriteria = new Criteria(Tenant.Fields.ACTIVE).is(true);
        if (StringUtils.isNotBlank(cloud)) {
            searchCriteria.and(Tenant.Fields.CLOUD).is(cloud.toUpperCase());
        }
        if (StringUtils.isNotBlank(tenantDisplayName)) {
            searchCriteria.and(Tenant.Fields.DISPLAY_NAME).is(tenantDisplayName.toUpperCase());
        }
        return searchCriteria;
    }

    @Override
    public void delete(final String tenantName) {
        final CriteriaDefinition searchCriteria = Criteria.where(Tenant.Fields.NAME).is(tenantName.toUpperCase());
        super.remove(Query.query(searchCriteria));
    }
}
