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
import org.springframework.data.mongodb.core.query.CriteriaDefinition;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.IParentDao;
import team.syndicate.entity.db.parent.Parent;
import team.syndicate.entity.db.parent.ParentType;

import java.util.Optional;

@Component
public class ParentDao extends BaseDao<Parent> implements IParentDao {

    @Autowired
    public ParentDao(@Qualifier("cdmMongoTemplate") MongoTemplate mongoTemplate) {
        super(mongoTemplate, Parent.class);
    }

    @Override
    public boolean isParentExist(final ParentType parentType) {
        final CriteriaDefinition searchCriteria = Criteria.where(Parent.Fields.TYPE).is(parentType)
                .and(Parent.Fields.DELETED).is(false);
        return super.exists(Query.query(searchCriteria));
    }

    @Override
    public Optional<Parent> find(final String parentId) {
        final CriteriaDefinition searchCriteria = Criteria.where(Parent.Fields.PARENT_ID).is(parentId)
                .and(Parent.Fields.DELETED).is(false);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public Optional<Parent> find(final ParentType parentType) {
        final CriteriaDefinition searchCriteria = Criteria.where(Parent.Fields.TYPE).is(parentType)
                .and(Parent.Fields.DELETED).is(false);
        return super.findOne(Query.query(searchCriteria));
    }
}
