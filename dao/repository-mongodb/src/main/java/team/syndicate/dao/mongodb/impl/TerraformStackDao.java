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

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.CompoundIndexDefinition;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.CriteriaDefinition;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.ITerraformStackDao;
import team.syndicate.entity.db.terraform.TerraformStack;
import team.syndicate.utils.CollectionUtils;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

@Component
public class TerraformStackDao extends BaseDao<TerraformStack> implements ITerraformStackDao {

    @Autowired
    public TerraformStackDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, TerraformStack.class);
        ensureIndexes(
                new CompoundIndexDefinition(new Document()
                        .append(TerraformStack.Fields.TENANT_NAME, 1)
                        .append(TerraformStack.Fields.TEMPLATE_NAME, 1)
                        .append(TerraformStack.Fields.CREATION_TIMESTAMP, -1)),
                new Index(TerraformStack.Fields.TEMPLATE_ID, Sort.Direction.ASC),
                new Index(TerraformStack.Fields.SERVICE_ENTRY_ID, Sort.Direction.ASC));
    }

    @Override
    public Optional<TerraformStack> findByTemplateId(String templateId) {
        CriteriaDefinition searchCriteria = Criteria.where(TerraformStack.Fields.TEMPLATE_ID).is(templateId);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public Optional<TerraformStack> findByStackId(String stackId) {
        CriteriaDefinition searchCriteria = Criteria.where(TerraformStack.Fields.STACK_ID).is(stackId);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public Collection<TerraformStack> findByTemplateName(String tenantName, String templateName) {
        CriteriaDefinition searchCriteria = Criteria.where(TerraformStack.Fields.TENANT_NAME).is(tenantName.toUpperCase())
                .and(TerraformStack.Fields.TEMPLATE_NAME).is(templateName);
        return super.find(Query.query(searchCriteria));
    }

    @Override
    public Optional<TerraformStack> findByTemplateName(String tenantName, String templateName, String stackId) {
        CriteriaDefinition searchCriteria = Criteria.where(TerraformStack.Fields.TENANT_NAME).is(tenantName.toUpperCase())
                .and(TerraformStack.Fields.TEMPLATE_NAME).is(templateName).and(TerraformStack.Fields.STACK_ID).is(stackId);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public Optional<TerraformStack> findByServiceEntryId(final String serviceEntryId) {
        CriteriaDefinition searchCriteria = Criteria.where(TerraformStack.Fields.SERVICE_ENTRY_ID).is(serviceEntryId);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public void updateStack(String stackId, Map<String, Object> fieldsToUpdate) {
        Query query = Query.query(Criteria.where(TerraformStack.Fields.STACK_ID).is(stackId));
        Update update = new Update();
        fieldsToUpdate.forEach(update::set);
        super.updateFirst(query, update);
    }

    @Override
    public Collection<TerraformStack> findByTenant(String tenantName, Collection<String> stackIds) {
        Criteria searchCriteria = Criteria.where(TerraformStack.Fields.TENANT_NAME).is(tenantName.toUpperCase());
        if (CollectionUtils.isNotEmpty(stackIds)) {
            searchCriteria.and(TerraformStack.Fields.STACK_ID).in(stackIds);
        }
        return super.find(Query.query(searchCriteria));
    }

    @Override
    public void delete(String stackId) {
        Query query = Query.query(Criteria.where(TerraformStack.Fields.STACK_ID).is(stackId));
        super.remove(query);
    }

    @Override
    public Collection<TerraformStack> findAllByTemplateId(final String templateId) {
        CriteriaDefinition searchCriteria = Criteria.where(TerraformStack.Fields.TEMPLATE_ID).is(templateId);
        return super.find(Query.query(searchCriteria));
    }
}
