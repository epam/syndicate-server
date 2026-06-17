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

package team.syndicate.entity.cadf.extension;

import team.syndicate.entity.db.terraform.TerraformTemplateDbUpdateParameters;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageInfo;

import java.util.Map;

public class CadfExtensionTerraformTemplateData {

    private String templateId;
    private TerraformTemplateDbUpdateParameters updateParameters;
    private String taskId;
    private String tenantName;
    private String cloud;
    private String templateName;
    private String templateDescription;
    private boolean multiStack;
    private boolean system;
    private Map<String, Object> metadata;
    private TerraformTemplateStorageInfo storageInfo;

    public String getTemplateId() {
        return templateId;
    }

    public CadfExtensionTerraformTemplateData withTemplateId(String templateId) {
        this.templateId = templateId;
        return this;
    }

    public TerraformTemplateDbUpdateParameters getUpdateParameters() {
        return updateParameters;
    }

    public CadfExtensionTerraformTemplateData withUpdateParameters(TerraformTemplateDbUpdateParameters updateContext) {
        this.updateParameters = updateContext;
        return this;
    }

    public String getTaskId() {
        return taskId;
    }

    public CadfExtensionTerraformTemplateData withTaskId(String taskId) {
        this.taskId = taskId;
        return this;
    }

    public String getTenantName() {
        return tenantName;
    }

    public CadfExtensionTerraformTemplateData withTenantName(String tenantName) {
        this.tenantName = tenantName;
        return this;
    }

    public String getCloud() {
        return cloud;
    }

    public CadfExtensionTerraformTemplateData withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public String getTemplateName() {
        return templateName;
    }

    public CadfExtensionTerraformTemplateData withTemplateName(String templateName) {
        this.templateName = templateName;
        return this;
    }

    public String getTemplateDescription() {
        return templateDescription;
    }

    public CadfExtensionTerraformTemplateData withTemplateDescription(String templateDescription) {
        this.templateDescription = templateDescription;
        return this;
    }

    public boolean isMultiStack() {
        return multiStack;
    }

    public CadfExtensionTerraformTemplateData withMultiStack(boolean multiStack) {
        this.multiStack = multiStack;
        return this;
    }

    public boolean isSystem() {
        return system;
    }

    public CadfExtensionTerraformTemplateData withSystem(boolean system) {
        this.system = system;
        return this;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public CadfExtensionTerraformTemplateData withMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
        return this;
    }

    public TerraformTemplateStorageInfo getStorageInfo() {
        return storageInfo;
    }

    public CadfExtensionTerraformTemplateData withStorageInfo(TerraformTemplateStorageInfo storageInfo) {
        this.storageInfo = storageInfo;
        return this;
    }
}
