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

package team.syndicate.dao.repository;

import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.entity.db.terraform.TerraformTemplateDbUpdateParameters;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface ITerraformTemplateDao {
    void delete(String templateId);

    Optional<TerraformTemplate> findByTemplateId(String templateId);

    Optional<TerraformTemplate> findByNameAndTenant(String name, String tenantName);

    Collection<TerraformTemplate> findByNamesAndTenant(String tenantName, Collection<String> names);

    TerraformTemplate save(TerraformTemplate terraformTemplate);

    boolean updateTemplateSet(String templateId, Map<String, Object> fieldsToUpdate);

    boolean updateTemplateUnset(String templateId, Collection<String> fieldsToUpdate);

    boolean updateTemplateAddToSet(String templateId, String field, Object valueToAdd);

    void pollQueuedTask(String templateId);

    Collection<TerraformTemplate> findTemplatesWithQueuedTasks();

    Optional<TerraformTemplate> findSystemTemplateByName(String templateName);

    String concatenateNestedField(String... fields);

    void updateTemplate(String templateId, TerraformTemplateDbUpdateParameters parameters);
}
