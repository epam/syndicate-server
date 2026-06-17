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

import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.CompoundIndexDefinition;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.CriteriaDefinition;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.ITerraformTemplateDao;
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.entity.db.terraform.TerraformTemplateDbUpdateParameters;
import team.syndicate.utils.CollectionUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Component
public class TerraformTemplateDao extends BaseDao<TerraformTemplate> implements ITerraformTemplateDao {

    @Autowired
    public TerraformTemplateDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, TerraformTemplate.class);
        ensureIndexes(
                new CompoundIndexDefinition(new Document()
                        .append(TerraformTemplate.Fields.TENANT_NAME, 1)
                        .append(TerraformTemplate.Fields.NAME, 1))
                        .unique(),

                new CompoundIndexDefinition(new Document()
                        .append(TerraformTemplate.Fields.TASKS_IN_PROGRESS, 1)
                        .append(TerraformTemplate.Fields.AUTO_TASK_QUEUE, 1)),

                new CompoundIndexDefinition(new Document()
                        .append(TerraformTemplate.Fields.SYSTEM, 1)
                        .append(TerraformTemplate.Fields.NAME, 1))
        );
    }

    private static Query getTemplateIdQuery(String templateId) {
        return Query.query(Criteria.where(TerraformTemplate.Fields.TEMPLATE_ID).is(templateId));
    }

    @Override
    public void delete(String templateId) {
        Query query = getTemplateIdQuery(templateId);
        super.remove(query);
    }

    @Override
    public Optional<TerraformTemplate> findByTemplateId(String templateId) {
        return super.findById(templateId);
    }

    @Override
    public Optional<TerraformTemplate> findByNameAndTenant(String name, String tenantName) {
        CriteriaDefinition searchCriteria = Criteria.where(TerraformTemplate.Fields.NAME).is(name)
                .and(TerraformTemplate.Fields.TENANT_NAME).is(tenantName.toUpperCase());
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public Collection<TerraformTemplate> findByNamesAndTenant(String tenantName, Collection<String> names) {
        Criteria searchCriteria = Criteria.where(TerraformTemplate.Fields.TENANT_NAME).is(tenantName.toUpperCase());
        if (CollectionUtils.isNotEmpty(names)) {
            searchCriteria.and(TerraformTemplate.Fields.NAME).in(names);
        }
        return super.find(Query.query(searchCriteria));
    }

    @Override
    public boolean updateTemplateSet(String templateId, Map<String, Object> fieldsToUpdate) {
        Query query = getTemplateIdQuery(templateId);
        Update update = new Update();
        fieldsToUpdate.forEach(update::set);
        UpdateResult updateResult = super.updateFirst(query, update);
        return updateResult.getModifiedCount() == 1;
    }

    @Override
    public boolean updateTemplateUnset(String templateId, Collection<String> fieldsToUpdate) {
        Query query = getTemplateIdQuery(templateId);
        Update update = new Update();
        fieldsToUpdate.forEach(update::unset);
        UpdateResult updateResult = super.updateFirst(query, update);
        return updateResult.getModifiedCount() == 1;
    }

    @Override
    public boolean updateTemplateAddToSet(String templateId, String field, Object valueToAdd) {
        Query query = getTemplateIdQuery(templateId);
        Update update = new Update().addToSet(field, valueToAdd);
        UpdateResult updateResult = super.updateFirst(query, update);
        return updateResult.getModifiedCount() == 1;
    }

    @Override
    public void pollQueuedTask(String templateId) {
        Query query = getTemplateIdQuery(templateId);
        Update update = new Update().pop(TerraformTemplate.Fields.AUTO_TASK_QUEUE, Update.Position.FIRST);
        super.updateFirst(query, update);
    }

    @Override
    public Collection<TerraformTemplate> findTemplatesWithQueuedTasks() {
        CriteriaDefinition searchCriteria = Criteria.where(TerraformTemplate.Fields.TASKS_IN_PROGRESS).is(Collections.emptyMap())
                .and(TerraformTemplate.Fields.AUTO_TASK_QUEUE).gt(Collections.emptyList());
        return super.find(Query.query(searchCriteria));
    }

    @Override
    public Optional<TerraformTemplate> findSystemTemplateByName(final String templateName) {
        CriteriaDefinition searchCriteria = Criteria.where(TerraformTemplate.Fields.NAME).is(templateName)
                .and(TerraformTemplate.Fields.SYSTEM).is(true);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public void updateTemplate(final String templateId, final TerraformTemplateDbUpdateParameters parameters) {
        final Criteria searchCriteria = Criteria.where(TerraformTemplate.Fields.TEMPLATE_ID).is(templateId);
        final Update update = new Update();
        Optional.ofNullable(parameters.getNewTemplateStatus())
                .ifPresent(statusParameter -> addSetClause(update, TerraformTemplate.Fields.STATUS, statusParameter));
        Optional.ofNullable(parameters.getNewProviders())
                .ifPresent(providersParameter -> addSetClause(update, TerraformTemplate.Fields.PROVIDERS, providersParameter));
        Optional.ofNullable(parameters.getNewTemplateVariables())
                .ifPresent(templateVariablesParameter -> addSetClause(update, TerraformTemplate.Fields.TEMPLATE_VARIABLES, templateVariablesParameter));
        Optional.ofNullable(parameters.getNewUserVariables())
                .ifPresent(userVariablesParameter -> addSetClause(update, TerraformTemplate.Fields.VARIABLES, userVariablesParameter));
        Optional.ofNullable(parameters.getNewTask())
                .map(TerraformTemplateDbUpdateParameters.UpdateParameter::parameterValue)
                .ifPresent(newTask -> {
                    final String field = concatenateNestedField(TerraformTemplate.Fields.TASKS_IN_PROGRESS, newTask.getTaskId());
                    update.set(field, newTask.getTask());
                });
        Optional.ofNullable(parameters.getNewAutoTask())
                .map(TerraformTemplateDbUpdateParameters.UpdateParameter::parameterValue)
                .ifPresent(autoTask -> update.addToSet(TerraformTemplate.Fields.AUTO_TASK_QUEUE, autoTask));
        Optional.ofNullable(parameters.getNewStorageInfo())
                .ifPresent(storageInfoParameter -> addSetClause(update, TerraformTemplate.Fields.STORAGE_INFO, storageInfoParameter));
        if (parameters.isUpdateLastModificationTimestamp()) {
            update.set(TerraformTemplate.Fields.LAST_MODIFICATION_TIMESTAMP, System.currentTimeMillis());
        }
        Optional.ofNullable(parameters.getNewStackId())
                .ifPresent(stackId -> addSetClause(update, TerraformTemplate.Fields.STACK_ID, stackId));
        Optional.ofNullable(parameters.getNewStackCreationTimestamp())
                .ifPresent(stackCreationTimestamp -> addSetClause(update, TerraformTemplate.Fields.STACK_CREATION_TIMESTAMP, stackCreationTimestamp));
        Optional.ofNullable(parameters.getNewStackModificationTimestamp())
                .ifPresent(stackModificationTimestamp -> addSetClause(update, TerraformTemplate.Fields.STACK_LAST_MODIFICATION_TIMESTAMP, stackModificationTimestamp));
        Optional.ofNullable(parameters.getNewErrorMessage())
                .ifPresent(newErrorMessage -> addSetClause(update, TerraformTemplate.Fields.ERROR_MESSAGE, newErrorMessage));
        if (!update.getUpdateObject().isEmpty()) {
            super.updateFirst(Query.query(searchCriteria), update);
        }
    }

    private <T> void addSetClause(final Update update,
                                  final String fieldName,
                                  final TerraformTemplateDbUpdateParameters.UpdateParameter<T> updateParameter) {
        update.set(fieldName, updateParameter.parameterValue());
    }
}
