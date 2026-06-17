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
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.IUserDao;
import team.syndicate.entity.db.user.User;

import java.util.Optional;

@Component
public class UserDao extends BaseDao<User> implements IUserDao {

    @Autowired
    public UserDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, User.class);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        Criteria searchCriteria = Criteria.where(User.Fields.EMAIL).is(email);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public Optional<User> findByName(String name) {
        Criteria searchCriteria = Criteria.where(User.Fields.NAME).is(name);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public Optional<User> findByAad(String aadId) {
        Criteria searchCriteria = Criteria.where(User.Fields.AAD_ID).is(aadId);
        return super.findOne(Query.query(searchCriteria));
    }
}
