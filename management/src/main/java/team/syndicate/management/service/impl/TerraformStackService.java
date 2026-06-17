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
import team.syndicate.dao.repository.ITerraformStackDao;
import team.syndicate.entity.db.paas.PlatformServiceEntry;
import team.syndicate.entity.db.terraform.TerraformStack;
import team.syndicate.entity.terraform.TerraformTemplateDto;
import team.syndicate.management.service.ITerraformStackService;
import team.syndicate.terraform.engine.terraform.integration.model.TemplateStatus;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;
import team.syndicate.utils.Asserts;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class TerraformStackService implements ITerraformStackService {

    private final ITerraformStackDao stackDao;

    @Autowired
    public TerraformStackService(ITerraformStackDao stackDao) {
        this.stackDao = stackDao;
    }

    @Override
    public TerraformStack createStack(TerraformTemplateDto terraformTemplateDto) {
        Asserts.notNull(terraformTemplateDto, "terraformTemplate");
        final TerraformStack stack = new TerraformStack()
                .withCloud(terraformTemplateDto.getCloud())
                .withTenantName(terraformTemplateDto.getTenantName())
                .withTemplateId(terraformTemplateDto.getTemplateId())
                .withTemplateName(terraformTemplateDto.getName())
                .withStatus(TemplateStatus.PENDING_PLANNING)
                .withDescription(terraformTemplateDto.getDescription())
                .withOwner(terraformTemplateDto.getOwner())
                .withProviders(terraformTemplateDto.getProviders())
                .withSubDirectory(getStackSubDirectory(terraformTemplateDto.getStorageInfo()))
                .withServiceEntryId(terraformTemplateDto.getServiceEntryId())
                .withMetadata(terraformTemplateDto.getMetadata());
        stackDao.save(stack);
        return stack;
    }

    private String getStackSubDirectory(TerraformTemplateStorageInfo storageInfo) {
        return Optional.ofNullable(storageInfo)
                .filter(info -> info.getStorageType().isGitBased())
                .map(TerraformTemplateStorageInfo::getStorageParams)
                .map(params -> params.get(TerraformTemplateStorageInfo.Fields.GIT_SUB_DIRECTORY))
                .orElse(null);
    }

    @Override
    public Optional<TerraformStack> getSingleStack(String templateId) {
        Asserts.notBlank(templateId, "templateId");

        return stackDao.findByTemplateId(templateId);
    }

    @Override
    public Optional<TerraformStack> getStack(String stackId) {
        Asserts.notBlank(stackId, "stackId");
        return stackDao.findByStackId(stackId);
    }

    @Override
    public Collection<TerraformStack> findByTemplateName(String tenantName, String templateName) {
        Asserts.notBlank(tenantName, "tenantName");
        Asserts.notBlank(templateName, "templateName");
        return stackDao.findByTemplateName(tenantName, templateName);
    }

    @Override
    public Optional<TerraformStack> findByTemplateName(String tenantName, String templateName, String stackId) {
        Asserts.notBlank(tenantName, "tenantName");
        Asserts.notBlank(templateName, "templateName");
        Asserts.notBlank(stackId, "stackId");
        return stackDao.findByTemplateName(tenantName, templateName, stackId);
    }

    @Override
    public Optional<TerraformStack> findByServiceEntry(final PlatformServiceEntry serviceEntry) {
        Asserts.notNull(serviceEntry, "serviceEntry");
        return stackDao.findByServiceEntryId(serviceEntry.getServiceEntryId());
    }

    @Override
    public void updateStackStatus(String stackId, TemplateStatus newStatus) {
        updateStackStatus(stackId, newStatus, 0L);
    }

    @Override
    public void updateStackStatus(String stackId, TemplateStatus newStatus, long modificationTimestamp) {
        updateStackStatus(stackId, newStatus, null, modificationTimestamp);
    }

    @Override
    public void updateStackStatus(String stackId, TemplateStatus newStatus, String errorMessage, long modificationTimestamp) {
        Asserts.notBlank(stackId, "stackId");
        Asserts.notNull(newStatus, "newStatus");

        Map<String, Object> fieldsToUpdate = HashMap.newHashMap(3);
        fieldsToUpdate.put(TerraformStack.Fields.STATUS, newStatus);
        fieldsToUpdate.put(TerraformStack.Fields.ERROR_MESSAGE, errorMessage);
        if (modificationTimestamp > 0L) {
            fieldsToUpdate.put(TerraformStack.Fields.LAST_MODIFICATION_TIMESTAMP, modificationTimestamp);
        }
        stackDao.updateStack(stackId, fieldsToUpdate);
    }

    @Override
    public void updateStackVariables(String stackId, Map<String, TerraformUserVariable> newVariables) {
        Asserts.notBlank(stackId, "stackId");
        stackDao.updateStack(stackId, Collections.singletonMap(TerraformStack.Fields.VARIABLES, newVariables));
    }

    @Override
    public void updateStackProviders(String stackId, Set<String> newProviders) {
        Asserts.notBlank(stackId, "stackId");
        stackDao.updateStack(stackId, Collections.singletonMap(TerraformStack.Fields.PROVIDERS, newProviders));
    }

    @Override
    public void updateStackSubDirectory(String stackId, String newSubDirectory) {
        Asserts.notBlank(stackId, "stackId");
        stackDao.updateStack(stackId, Collections.singletonMap(TerraformStack.Fields.SUB_DIRECTORY, newSubDirectory));
    }

    @Override
    public Collection<TerraformStack> findByTenant(String tenantName, Collection<String> stackIds) {
        Asserts.notBlank(tenantName, "tenantName");
        return stackDao.findByTenant(tenantName, stackIds);
    }

    @Override
    public void delete(String stackId) {
        Asserts.notBlank(stackId, "stackId");
        stackDao.delete(stackId);
    }

    @Override
    public void updateStackOutput(String stackId, Map<String, Object> output) {
        Asserts.notBlank(stackId, "stackId");
        stackDao.updateStack(stackId, Collections.singletonMap(TerraformStack.Fields.OUTPUT, output));
    }

    @Override
    public void updateStackMetadata(String stackId, Map<String, Object> metadata) {
        Asserts.notBlank(stackId, "stackId");
        stackDao.updateStack(stackId, Collections.singletonMap(TerraformStack.Fields.METADATA, metadata));
    }

    @Override
    public Collection<TerraformStack> findByTemplateId(final String templateId) {
        Asserts.notBlank(templateId, "templateId");
        return stackDao.findAllByTemplateId(templateId);
    }
}
