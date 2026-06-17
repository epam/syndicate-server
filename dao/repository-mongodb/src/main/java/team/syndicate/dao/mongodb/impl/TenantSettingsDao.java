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
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.ITenantSettingsDao;
import team.syndicate.entity.db.setting.TenantSettings;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class TenantSettingsDao extends BaseDao<TenantSettings> implements ITenantSettingsDao {

    @Autowired
    public TenantSettingsDao(@Qualifier("cdmMongoTemplate") MongoTemplate mongoTemplate) {
        super(mongoTemplate, TenantSettings.class);
    }

    @Override
    public Optional<TenantSettings> findForTenant(String tenantName) {
        Criteria searchCriteria = Criteria.where(TenantSettings.Fields.KEY).is("SEP_SETTINGS")
                .and(TenantSettings.Fields.TENANT).is(tenantName);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public List<TenantSettings> findForTenants(List<String> tenants) {
        Criteria criteria = Criteria.where(TenantSettings.Fields.TENANT).in(tenants)
                .and(TenantSettings.Fields.KEY).is("SEP_SETTINGS");
        Query query = Query.query(criteria);
        return new ArrayList<>(find(query));
    }
}
