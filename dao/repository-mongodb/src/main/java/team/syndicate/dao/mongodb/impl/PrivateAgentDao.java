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
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.CriteriaDefinition;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.IPrivateAgentDao;
import team.syndicate.entity.db.agent.PrivateAgentInfo;
import team.syndicate.entity.db.agent.PrivateAgentRegionInfo;
import team.syndicate.entity.db.agent.PrivateAgentTenantInfo;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

@Component
public class PrivateAgentDao extends BaseDao<PrivateAgentInfo> implements IPrivateAgentDao {

    @Autowired
    public PrivateAgentDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, PrivateAgentInfo.class);
    }

    @Override
    public Optional<PrivateAgentInfo> findByAgentId(String agentId) {
        return super.findById(agentId);
    }

    @Override
    public void update(String agentId, Map<String, Object> fieldsToUpdate) {
        Query query = Query.query(Criteria.where(PrivateAgentInfo.Fields.AGENT_ID).is(agentId));
        Update update = new Update();
        fieldsToUpdate.forEach(update::set);
        super.updateFirst(query, update);
    }

    @Override
    public boolean isAgentExist(final String agentId) {
        final CriteriaDefinition searchCriteria = Criteria.where(PrivateAgentInfo.Fields.AGENT_ID).is(agentId);
        return super.exists(Query.query(searchCriteria));
    }

    @Override
    public Collection<PrivateAgentInfo> find(final String cloud, final String tenantDisplayName,
                                             final Collection<String> regionNames) {
        final String cloudInfoField = concatenateNestedField(PrivateAgentInfo.Fields.INFO, cloud);
        final String tenantNameField = concatenateNestedField(PrivateAgentRegionInfo.Fields.RELATED_TENANTS, PrivateAgentTenantInfo.Fields.TENANT_NAME);
        final CriteriaDefinition searchCriteria = Criteria.where(cloudInfoField).elemMatch(
                Criteria.where(PrivateAgentRegionInfo.Fields.REGION_NAME).in(regionNames)
                        .and(tenantNameField).is(tenantDisplayName)
        );
        return super.find(Query.query(searchCriteria));
    }

    @Override
    public Optional<PrivateAgentInfo> find(final String cloud, final String tenantDisplayName, final String regionName) {
        final String cloudInfoField = concatenateNestedField(PrivateAgentInfo.Fields.INFO, cloud);
        final String tenantNameField = concatenateNestedField(PrivateAgentRegionInfo.Fields.RELATED_TENANTS, PrivateAgentTenantInfo.Fields.TENANT_NAME);
        final CriteriaDefinition searchCriteria = Criteria.where(cloudInfoField).elemMatch(
                Criteria.where(PrivateAgentRegionInfo.Fields.REGION_NAME).is(regionName.toUpperCase())
                        .and(tenantNameField).is(tenantDisplayName.toUpperCase())
        );
        return super.findOne(Query.query(searchCriteria));
    }
}
