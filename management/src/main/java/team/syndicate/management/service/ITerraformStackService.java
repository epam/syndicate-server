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

package team.syndicate.management.service;

import team.syndicate.entity.db.paas.PlatformServiceEntry;
import team.syndicate.entity.db.terraform.TerraformStack;
import team.syndicate.entity.terraform.TerraformTemplateDto;
import team.syndicate.terraform.engine.terraform.integration.model.TemplateStatus;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface ITerraformStackService {

    TerraformStack createStack(TerraformTemplateDto terraformTemplateDto);

    Optional<TerraformStack> getSingleStack(String templateId);

    Optional<TerraformStack> getStack(String stackId);

    Collection<TerraformStack> findByTemplateName(String tenantName, String templateName);

    Optional<TerraformStack> findByTemplateName(String tenantName, String templateName, String stackId);

    Optional<TerraformStack> findByServiceEntry(PlatformServiceEntry serviceEntry);

    void updateStackStatus(String stackId, TemplateStatus newStatus);

    void updateStackStatus(String stackId, TemplateStatus newStatus, long modificationTimestamp);

    void updateStackStatus(String stackId, TemplateStatus newStatus, String errorMessage, long modificationTimestamp);

    void updateStackVariables(String stackId, Map<String, TerraformUserVariable> newVariables);

    void updateStackProviders(String stackId, Set<String> newProviders);

    void updateStackSubDirectory(String stackId, String newSubDirectory);

    Collection<TerraformStack> findByTenant(String tenantName, Collection<String> stackIds);

    void delete(String stackId);

    void updateStackOutput(String stackId, Map<String, Object> output);

    void updateStackMetadata(String stackId, Map<String, Object> metadata);

    Collection<TerraformStack> findByTemplateId(String templateId);
}
