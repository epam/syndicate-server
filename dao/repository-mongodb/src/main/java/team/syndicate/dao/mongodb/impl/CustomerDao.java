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
import team.syndicate.dao.repository.ICustomerDao;
import team.syndicate.entity.db.customer.Customer;

import java.util.Optional;

@Component
public class CustomerDao extends BaseDao<Customer> implements ICustomerDao {

    @Autowired
    public CustomerDao(@Qualifier("cdmMongoTemplate") MongoTemplate mongoTemplate) {
        super(mongoTemplate, Customer.class);
    }

    @Override
    public Optional<Customer> findByName(String name, boolean includeInactive) {
        Criteria searchCriteria = Criteria.where(Customer.Fields.NAME).is(name);
        if (!includeInactive) {
            searchCriteria.and(Customer.Fields.ACTIVE).is(true);
        }
        return super.findOne(Query.query(searchCriteria));
    }

}
