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
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.ISdkKeyDao;
import team.syndicate.entity.db.auth.SdkKey;

import java.util.Optional;

@Component
public class SdkKeyDao extends BaseDao<SdkKey> implements ISdkKeyDao {

    @Autowired
    public SdkKeyDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, SdkKey.class);
    }

    @Override
    public Optional<SdkKey> findByAccessKey(String accessKey, boolean includeExpired) {
        Criteria searchCriteria = buildSearchByAccessKeyCriteria(accessKey, includeExpired);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public Optional<SdkKey> getOwnerByAccessKey(String accessKey, boolean includeExpired) {
        Criteria searchCriteria = buildSearchByAccessKeyCriteria(accessKey, includeExpired);
        Query query = Query.query(searchCriteria);
        query.fields().include(SdkKey.Fields.PRINCIPAL);
        return super.findOne(query);
    }

    private Criteria buildSearchByAccessKeyCriteria(String accessKey, boolean includeExpired) {
        Criteria searchCriteria = Criteria.where(SdkKey.Fields.ACCESS_KEY).is(accessKey);
        if (!includeExpired) {
            searchCriteria.and(SdkKey.Fields.EXPIRATION).gt(System.currentTimeMillis());
        }
        return searchCriteria;
    }

    @Override
    public boolean isKeyExist(String accessKey) {
        CriteriaDefinition searchCriteria = Criteria.where(SdkKey.Fields.ACCESS_KEY).is(accessKey)
                .and(SdkKey.Fields.EXPIRATION).gt(System.currentTimeMillis());
        long count = super.count(Query.query(searchCriteria));
        return count == 1;
    }
}
