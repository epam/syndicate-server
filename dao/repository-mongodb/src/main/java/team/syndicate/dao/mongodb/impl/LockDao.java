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
import team.syndicate.dao.repository.ILockDao;
import team.syndicate.entity.db.lock.Lock;

import java.util.Optional;

@Component
public class LockDao extends BaseDao<Lock> implements ILockDao {

    @Autowired
    public LockDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, Lock.class);
    }

    @Override
    public Optional<Lock> findByType(String lockType) {
        final Criteria searchCriteria = getTypeCriteria(lockType);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public void delete(final String lockType) {
        final Criteria searchCriteria = getTypeCriteria(lockType);
        super.remove(Query.query(searchCriteria));
    }

    private Criteria getTypeCriteria(final String lockType) {
        return Criteria.where(Lock.Fields.TYPE).is(lockType);
    }
}
