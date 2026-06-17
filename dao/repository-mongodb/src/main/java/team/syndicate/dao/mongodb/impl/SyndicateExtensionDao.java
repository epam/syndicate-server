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
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.ISyndicateExtensionDao;
import team.syndicate.entity.db.extension.SyndicateExtension;

import java.util.Map;

@Component
public class SyndicateExtensionDao extends BaseDao<SyndicateExtension> implements ISyndicateExtensionDao {

    @Autowired
    public SyndicateExtensionDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, SyndicateExtension.class);
    }

    @Override
    public void updateSet(final String extensionId, final Map<String, Object> fieldsToUpdate) {
        final Criteria searchCriteria = Criteria.where(SyndicateExtension.Fields.EXTENSION_ID).is(extensionId);
        final Update update = new Update();
        fieldsToUpdate.forEach(update::set);
        super.updateFirst(Query.query(searchCriteria), update);
    }
}
