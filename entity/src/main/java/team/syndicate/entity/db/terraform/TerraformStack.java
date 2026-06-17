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

package team.syndicate.entity.db.terraform;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;
import team.syndicate.terraform.engine.terraform.integration.model.TemplateStatus;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Document(collection = "TerraformStacks")
public class TerraformStack implements DbEntity {

    @Id
    private String stackId;
    @Field(TerraformStack.Fields.CLOUD)
    @JsonProperty(TerraformStack.Fields.CLOUD)
    private String cloud;
    @Field(TerraformStack.Fields.TENANT_NAME)
    @JsonProperty(TerraformStack.Fields.TENANT_NAME)
    private String tenantName;
    @Field(TerraformStack.Fields.TEMPLATE_ID)
    @JsonProperty(TerraformStack.Fields.TEMPLATE_ID)
    private String templateId;
    @Field(TerraformStack.Fields.TEMPLATE_NAME)
    @JsonProperty(TerraformStack.Fields.TEMPLATE_NAME)
    private String templateName;
    @Field(TerraformStack.Fields.STATUS)
    @JsonProperty(TerraformStack.Fields.STATUS)
    private TemplateStatus status;
    @Field(TerraformStack.Fields.DESCRIPTION)
    @JsonProperty(TerraformStack.Fields.DESCRIPTION)
    private String description;
    @Field(TerraformStack.Fields.OWNER)
    @JsonProperty(TerraformStack.Fields.OWNER)
    private String owner;
    @Field(TerraformStack.Fields.PROVIDERS)
    @JsonProperty(TerraformStack.Fields.PROVIDERS)
    private Set<String> providers;
    @Field(TerraformStack.Fields.VARIABLES)
    @JsonProperty(TerraformStack.Fields.VARIABLES)
    private Map<String, TerraformUserVariable> variables;
    @Field(TerraformStack.Fields.SUB_DIRECTORY)
    @JsonProperty(TerraformStack.Fields.SUB_DIRECTORY)
    private String subDirectory;
    @Field(TerraformStack.Fields.SERVICE_ENTRY_ID)
    @JsonProperty(TerraformStack.Fields.SERVICE_ENTRY_ID)
    private String serviceEntryId;
    @Field(TerraformStack.Fields.CREATION_TIMESTAMP)
    @JsonProperty(TerraformStack.Fields.CREATION_TIMESTAMP)
    private long creationTimestamp;
    @Field(TerraformStack.Fields.LAST_MODIFICATION_TIMESTAMP)
    @JsonProperty(TerraformStack.Fields.LAST_MODIFICATION_TIMESTAMP)
    private long lastModificationTimestamp;
    @Field(TerraformStack.Fields.OUTPUT)
    @JsonProperty(TerraformStack.Fields.OUTPUT)
    private Map<String, Object> output;
    @Field(TerraformStack.Fields.METADATA)
    @JsonProperty(TerraformStack.Fields.METADATA)
    private Map<String, Object> metadata;
    @Field(TerraformStack.Fields.ERROR_MESSAGE)
    @JsonProperty(TerraformStack.Fields.ERROR_MESSAGE)
    private String errorMessage;

    public TerraformStack() {
        this.stackId = UUID.randomUUID().toString();
        this.creationTimestamp = System.currentTimeMillis();
    }

    public String getStackId() {
        return stackId;
    }

    public String getCloud() {
        return cloud;
    }

    public TerraformStack withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public String getTenantName() {
        return tenantName;
    }

    public TerraformStack withTenantName(String tenantName) {
        this.tenantName = tenantName;
        return this;
    }

    public String getTemplateId() {
        return templateId;
    }

    public TerraformStack withTemplateId(String templateId) {
        this.templateId = templateId;
        return this;
    }

    public String getTemplateName() {
        return templateName;
    }

    public TerraformStack withTemplateName(String templateName) {
        this.templateName = templateName;
        return this;
    }

    public TemplateStatus getStatus() {
        return status;
    }

    public TerraformStack withStatus(TemplateStatus status) {
        this.status = status;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public TerraformStack withDescription(String description) {
        this.description = description;
        return this;
    }

    public String getOwner() {
        return owner;
    }

    public TerraformStack withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public Set<String> getProviders() {
        return providers;
    }

    public TerraformStack withProviders(Set<String> providers) {
        this.providers = providers;
        return this;
    }

    public Map<String, TerraformUserVariable> getVariables() {
        return variables;
    }

    public TerraformStack withVariables(Map<String, TerraformUserVariable> variables) {
        this.variables = variables;
        return this;
    }

    public String getSubDirectory() {
        return subDirectory;
    }

    public TerraformStack withSubDirectory(String subDirectory) {
        this.subDirectory = subDirectory;
        return this;
    }

    public String getServiceEntryId() {
        return serviceEntryId;
    }

    public TerraformStack withServiceEntryId(String serviceEntryId) {
        this.serviceEntryId = serviceEntryId;
        return this;
    }

    public long getCreationTimestamp() {
        return creationTimestamp;
    }

    public long getLastModificationTimestamp() {
        return lastModificationTimestamp;
    }

    public TerraformStack withLastModificationTimestamp(long lastModificationTimestamp) {
        this.lastModificationTimestamp = lastModificationTimestamp;
        return this;
    }

    public Map<String, Object> getOutput() {
        return output;
    }

    public TerraformStack withOutput(Map<String, Object> output) {
        this.output = output;
        return this;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public TerraformStack withMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
        return this;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public TerraformStack withErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        return this;
    }

    public static final class Fields {
        public static final String STACK_ID = "stackId";
        public static final String CLOUD = "cloud";
        public static final String TENANT_NAME = "tenantName";
        public static final String TEMPLATE_ID = "templateId";
        public static final String TEMPLATE_NAME = "templateName";
        public static final String STATUS = "status";
        public static final String DESCRIPTION = "description";
        public static final String OWNER = "owner";
        public static final String PROVIDERS = "providers";
        public static final String VARIABLES = "variables";
        public static final String SUB_DIRECTORY = "subDirectory";
        public static final String SERVICE_ENTRY_ID = "serviceEntryId";
        public static final String CREATION_TIMESTAMP = "creationTimestamp";
        public static final String LAST_MODIFICATION_TIMESTAMP = "lastModificationTimestamp";
        public static final String OUTPUT = "output";
        public static final String METADATA = "metadata";
        public static final String ERROR_MESSAGE = "errorMessage";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
