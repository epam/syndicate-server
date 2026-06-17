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

import team.syndicate.terraform.engine.terraform.integration.model.TemplateStatus;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;

import java.util.Map;
import java.util.Set;

public class CadfExtensionTerraformStackData {

    private String stackId;
    private String cloud;
    private String tenantName;
    private String templateId;
    private String templateName;
    private TemplateStatus status;
    private String description;
    private String owner;
    private Set<String> providers;
    private TerraformTemplateStorageInfo storageInfo;
    private String subDirectory;
    private Long modificationTimestamp;
    private Map<String, TerraformUserVariable> variables;
    private Map<String, Object> output;
    private Map<String, Object> metadata;
    private String errorMessage;

    public String getStackId() {
        return stackId;
    }

    public CadfExtensionTerraformStackData withStackId(String stackId) {
        this.stackId = stackId;
        return this;
    }

    public String getCloud() {
        return cloud;
    }

    public CadfExtensionTerraformStackData withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public String getTenantName() {
        return tenantName;
    }

    public CadfExtensionTerraformStackData withTenantName(String tenantName) {
        this.tenantName = tenantName;
        return this;
    }

    public String getTemplateId() {
        return templateId;
    }

    public CadfExtensionTerraformStackData withTemplateId(String templateId) {
        this.templateId = templateId;
        return this;
    }

    public String getTemplateName() {
        return templateName;
    }

    public CadfExtensionTerraformStackData withTemplateName(String templateName) {
        this.templateName = templateName;
        return this;
    }

    public TemplateStatus getStatus() {
        return status;
    }

    public CadfExtensionTerraformStackData withStatus(TemplateStatus status) {
        this.status = status;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public CadfExtensionTerraformStackData withDescription(String description) {
        this.description = description;
        return this;
    }

    public String getOwner() {
        return owner;
    }

    public CadfExtensionTerraformStackData withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public Set<String> getProviders() {
        return providers;
    }

    public CadfExtensionTerraformStackData withProviders(Set<String> providers) {
        this.providers = providers;
        return this;
    }

    public TerraformTemplateStorageInfo getStorageInfo() {
        return storageInfo;
    }

    public CadfExtensionTerraformStackData withStorageInfo(TerraformTemplateStorageInfo storageInfo) {
        this.storageInfo = storageInfo;
        return this;
    }

    public String getSubDirectory() {
        return subDirectory;
    }

    public CadfExtensionTerraformStackData withSubDirectory(String subDirectory) {
        this.subDirectory = subDirectory;
        return this;
    }

    public Long getModificationTimestamp() {
        return modificationTimestamp;
    }

    public CadfExtensionTerraformStackData withModificationTimestamp(Long modificationTimestamp) {
        this.modificationTimestamp = modificationTimestamp;
        return this;
    }

    public Map<String, TerraformUserVariable> getVariables() {
        return variables;
    }

    public CadfExtensionTerraformStackData withVariables(Map<String, TerraformUserVariable> variables) {
        this.variables = variables;
        return this;
    }

    public Map<String, Object> getOutput() {
        return output;
    }

    public CadfExtensionTerraformStackData withOutput(Map<String, Object> output) {
        this.output = output;
        return this;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public CadfExtensionTerraformStackData withMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
        return this;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public CadfExtensionTerraformStackData withErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        return this;
    }
}
