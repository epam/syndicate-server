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

import team.syndicate.entity.db.terraform.TerraformStack;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface ITerraformStackDao {

    Optional<TerraformStack> findByTemplateId(String templateId);

    Optional<TerraformStack> findByStackId(String stackId);

    TerraformStack save(TerraformStack terraformStack);

    Collection<TerraformStack> findByTemplateName(String tenantName, String templateName);

    Optional<TerraformStack> findByTemplateName(String tenantName, String templateName, String stackId);

    Optional<TerraformStack> findByServiceEntryId(String serviceEntryId);

    void updateStack(String stackId, Map<String, Object> fieldsToUpdate);

    Collection<TerraformStack> findByTenant(String tenantName, Collection<String> stackIds);

    void delete(String stackId);

    Collection<TerraformStack> findAllByTemplateId(String templateId);
}
