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

package team.syndicate.core.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.entity.db.tenant.Tenant;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */
@Component
public class RunInformationDao extends BaseDao<Tenant> {
    @Autowired
    public RunInformationDao(@Qualifier("cdmMongoTemplate") MongoTemplate mongoTemplate) {
        super(mongoTemplate, Tenant.class);
    }

    public List<Tenant> findRunsByNames(List<String> names) {
        Criteria criteria = Criteria.where(Tenant.Fields.NAME).in(names);
        Query query = Query.query(criteria);
        return new ArrayList<>(find(query));
    }

    public Optional<Tenant> findRunByName(String name) {
        Criteria criteria = Criteria.where(Tenant.Fields.NAME).is(name);
        Query query = Query.query(criteria);
        return findOne(query);
    }
}
