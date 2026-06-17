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

package team.syndicate.management.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.dao.repository.ITerraformTemplateDao;
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.entity.db.terraform.TerraformTemplateDbUpdateParameters;
import team.syndicate.management.service.ITerraformTemplateService;
import team.syndicate.utils.Asserts;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

@Service
public class TerraformTemplateService implements ITerraformTemplateService {

    private final ITerraformTemplateDao terraformTemplateDao;

    @Autowired
    public TerraformTemplateService(ITerraformTemplateDao terraformTemplateDao) {
        this.terraformTemplateDao = terraformTemplateDao;
    }

    @Override
    public boolean isTemplateExist(String name, String tenantName) {
        Asserts.notBlank(name, "name");
        Asserts.notBlank(tenantName, "tenantName");

        return terraformTemplateDao.findByNameAndTenant(name, tenantName).isPresent();
    }

    @Override
    public void save(TerraformTemplate terraformTemplate) {
        Asserts.notNull(terraformTemplate, "terraformTemplate");
        terraformTemplateDao.save(terraformTemplate);
    }

    @Override
    public void delete(String templateId) {
        Asserts.notNull(templateId, "templateId");
        terraformTemplateDao.delete(templateId);
    }

    @Override
    public Collection<TerraformTemplate> find(String tenantName, Collection<String> templateNames) {
        Asserts.notBlank(tenantName, "tenantName");
        return terraformTemplateDao.findByNamesAndTenant(tenantName, templateNames);
    }

    @Override
    public Optional<TerraformTemplate> find(String tenantName, String templateName) {
        Asserts.notBlank(tenantName, "tenantName");
        Asserts.notBlank(templateName, "templateName");
        return terraformTemplateDao.findByNameAndTenant(templateName, tenantName);
    }

    @Override
    public Optional<TerraformTemplate> find(String templateId) {
        Asserts.notBlank(templateId, "templateId");
        return terraformTemplateDao.findByTemplateId(templateId);
    }

    @Override
    public void removeTask(String templateId, String taskId) {
        Asserts.notBlank(templateId, "templateId");
        Asserts.notBlank(taskId, "taskId");

        final String field = terraformTemplateDao.concatenateNestedField(TerraformTemplate.Fields.TASKS_IN_PROGRESS, taskId);
        terraformTemplateDao.updateTemplateUnset(templateId, Collections.singleton(field));
    }

    @Override
    public void pollQueuedTask(final String templateId) {
        Asserts.notBlank(templateId, "templateId");
        terraformTemplateDao.pollQueuedTask(templateId);
    }

    @Override
    public Collection<TerraformTemplate> findTemplatesWithQueuedTasks() {
        return terraformTemplateDao.findTemplatesWithQueuedTasks();
    }

    @Override
    public Optional<TerraformTemplate> findSystemTemplateByName(final String templateName) {
        Asserts.notBlank(templateName, "templateName");
        return terraformTemplateDao.findSystemTemplateByName(templateName);
    }

    @Override
    public void updateTemplate(final String templateId, final TerraformTemplateDbUpdateParameters updateParameters) {
        Asserts.notBlank(templateId, "templateId");
        Asserts.notNull(updateParameters, "updateParameters");
        terraformTemplateDao.updateTemplate(templateId, updateParameters);
    }
}
