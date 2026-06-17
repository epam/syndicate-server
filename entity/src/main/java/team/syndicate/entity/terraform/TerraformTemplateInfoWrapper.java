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

package team.syndicate.entity.terraform;

import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.terraform.engine.management.interfaces.model.ITerraformEngineTemplateInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TemplateStatus;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateVariable;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;
import team.syndicate.terraform.engine.terraform.integration.task.TerraformTask;

import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class TerraformTemplateInfoWrapper implements ITerraformEngineTemplateInfo {

    private final TerraformTemplate template;

    public TerraformTemplateInfoWrapper(TerraformTemplate template) {
        this.template = template;
    }

    @Override
    public String getTemplateId() {
        return template.getTemplateId();
    }

    @Override
    public String getName() {
        return template.getName();
    }

    @Override
    public String getDescription() {
        return template.getDescription();
    }

    @Override
    public String getTenantName() {
        return template.getTenantName();
    }

    @Override
    public String getTenantDisplayName() {
        return template.getTenantDisplayName();
    }

    @Override
    public String getCloud() {
        return template.getCloud();
    }

    @Override
    public String getOwner() {
        return template.getOwner();
    }

    @Override
    public TemplateStatus getStatus() {
        return template.getStatus();
    }

    @Override
    public Map<String, TerraformTask> getTasksInProgress() {
        return template.getTasksInProgress();
    }

    @Override
    public Queue<String> getAutoTaskQueue() {
        return template.getAutoTaskQueue();
    }

    @Override
    public boolean isMultiStack() {
        return template.isMultiStack();
    }

    @Override
    public Set<String> getProviders() {
        return template.getProviders();
    }

    @Override
    public String getTemplateFileName() {
        return template.getTemplateFileName();
    }

    @Override
    public boolean isSystem() {
        return template.isSystem();
    }

    @Override
    public Map<String, TerraformUserVariable> getUserVariables() {
        return template.getVariables();
    }

    @Override
    public Map<String, TerraformTemplateVariable> getTemplateVariables() {
        return template.getTemplateVariables();
    }

    @Override
    public Map<String, Object> getMetadata() {
        return template.getMetadata();
    }

    @Override
    public String buildLockIdentifier() {
        return "TerraformTemplate-" + getTemplateId();
    }

    @Override
    public TerraformTemplateStorageInfo getStorageInfo() {
        return template.getStorageInfo();
    }
}
