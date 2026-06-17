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

package team.syndicate.dao.mongodb;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import team.syndicate.entity.db.DbEntity;

import java.util.Collection;
import java.util.Optional;

public abstract class BaseReadOnlyDao<T extends DbEntity> {

    protected final MongoTemplate mongoTemplate;
    protected final Class<T> entityClass;

    protected BaseReadOnlyDao(MongoTemplate mongoTemplate,
                              Class<T> entityClass) {
        this.mongoTemplate = mongoTemplate;
        this.entityClass = entityClass;
    }

    public Collection<T> findAll() {
        return mongoTemplate.findAll(entityClass);
    }

    public Optional<T> findById(String id) {
        return Optional.ofNullable(mongoTemplate.findById(id, entityClass));
    }

    protected Optional<T> findOne(Query query) {
        return Optional.ofNullable(mongoTemplate.findOne(query, entityClass));
    }

    protected Collection<T> find(Query query) {
        return mongoTemplate.find(query, entityClass);
    }

    protected long count(Query query) {
        return mongoTemplate.count(query, entityClass);
    }

    protected boolean exists(Query query) {
        return mongoTemplate.exists(query, entityClass);
    }

    public String concatenateNestedField(String... fields) {
        return String.join(".", fields);
    }
}
