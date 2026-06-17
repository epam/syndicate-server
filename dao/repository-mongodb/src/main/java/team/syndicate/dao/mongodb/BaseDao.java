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

import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.index.IndexDefinition;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import team.syndicate.entity.db.DbEntity;

import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;

public abstract class BaseDao<T extends DbEntity> extends BaseReadOnlyDao<T> {

    protected BaseDao(MongoTemplate mongoTemplate,
                      Class<T> entityClass) {
        super(mongoTemplate, entityClass);
    }

    protected void ensureIndexes(IndexDefinition... indexDefinitions) {
        Arrays.stream(indexDefinitions)
                .forEach(index -> mongoTemplate.indexOps(entityClass).ensureIndex(index));
    }

    public T save(T entity) {
        return mongoTemplate.save(entity);
    }

    public void save(Collection<T> entities) {
        mongoTemplate.insertAll(entities);
    }

    public void delete(T entity) {
        mongoTemplate.remove(entity);
    }

    protected UpdateResult updateFirst(Query query, Update update) {
        return mongoTemplate.updateFirst(query, update, entityClass);
    }

    protected UpdateResult updateMulti(Query query, Update update) {
        return mongoTemplate.updateMulti(query, update, entityClass);
    }

    protected Optional<T> findAndModify(Query query, Update update) {
        return Optional.ofNullable(mongoTemplate.findAndModify(query, update,
                FindAndModifyOptions.options().returnNew(true), entityClass));
    }

    protected long remove(Query query) {
        final DeleteResult result = mongoTemplate.remove(query, entityClass);
        return result.getDeletedCount();
    }

    protected boolean removeWithStatus(Query query) {
        return remove(query) > 0L;
    }

    protected Collection<T> aggregate(final Aggregation aggregation) {
        final AggregationResults<T> aggregationResults = mongoTemplate.aggregate(aggregation, entityClass, entityClass);
        return aggregationResults.getMappedResults();
    }
}
