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
import team.syndicate.terraform.engine.terraform.integration.model.TemplateFormat;
import team.syndicate.terraform.engine.terraform.integration.model.TemplateStatus;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateVariable;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;
import team.syndicate.terraform.engine.terraform.integration.task.TerraformTask;

import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

@Document(collection = "TerraformTemplates")
public class TerraformTemplate implements DbEntity {

    @Id
    private String templateId;
    @Field(TerraformTemplate.Fields.NAME)
    @JsonProperty(TerraformTemplate.Fields.NAME)
    private String name;
    @Field(TerraformTemplate.Fields.DESCRIPTION)
    @JsonProperty(TerraformTemplate.Fields.DESCRIPTION)
    private String description;
    @Field(TerraformTemplate.Fields.TENANT_NAME)
    @JsonProperty(TerraformTemplate.Fields.TENANT_NAME)
    private String tenantName;
    @Field(TerraformTemplate.Fields.TENANT_DISPLAY_NAME)
    @JsonProperty(TerraformTemplate.Fields.TENANT_DISPLAY_NAME)
    private String tenantDisplayName;
    @Field(TerraformTemplate.Fields.CLOUD)
    @JsonProperty(TerraformTemplate.Fields.CLOUD)
    private String cloud;
    @Field(TerraformTemplate.Fields.STATUS)
    @JsonProperty(TerraformTemplate.Fields.STATUS)
    private TemplateStatus status;
    @Field(TerraformTemplate.Fields.FORMAT)
    @JsonProperty(TerraformTemplate.Fields.FORMAT)
    private TemplateFormat format;
    @Field(TerraformTemplate.Fields.OWNER)
    @JsonProperty(TerraformTemplate.Fields.OWNER)
    private String owner;
    @Field(TerraformTemplate.Fields.MULTI_STACK)
    @JsonProperty(TerraformTemplate.Fields.MULTI_STACK)
    private boolean multiStack;
    @Field(TerraformTemplate.Fields.PROVIDERS)
    @JsonProperty(TerraformTemplate.Fields.PROVIDERS)
    private Set<String> providers;
    @Field(TerraformTemplate.Fields.TASKS_IN_PROGRESS)
    @JsonProperty(TerraformTemplate.Fields.TASKS_IN_PROGRESS)
    private Map<String, TerraformTask> tasksInProgress = new ConcurrentHashMap<>();
    @Field(TerraformTemplate.Fields.AUTO_TASK_QUEUE)
    @JsonProperty(TerraformTemplate.Fields.AUTO_TASK_QUEUE)
    private ConcurrentLinkedQueue<String> autoTaskQueue = new ConcurrentLinkedQueue<>();
    @Field(TerraformTemplate.Fields.VARIABLES)
    @JsonProperty(TerraformTemplate.Fields.VARIABLES)
    private Map<String, TerraformUserVariable> variables = new HashMap<>();
    @Field(TerraformTemplate.Fields.TEMPLATE_VARIABLES)
    @JsonProperty(TerraformTemplate.Fields.TEMPLATE_VARIABLES)
    private Map<String, TerraformTemplateVariable> templateVariables = new HashMap<>();
    @Field(TerraformTemplate.Fields.STORAGE_INFO)
    @JsonProperty(TerraformTemplate.Fields.STORAGE_INFO)
    private TerraformTemplateStorageInfo storageInfo;
    @Field(TerraformTemplate.Fields.SYSTEM)
    @JsonProperty(TerraformTemplate.Fields.SYSTEM)
    private boolean system;
    @Field(TerraformTemplate.Fields.CREATION_TIMESTAMP)
    @JsonProperty(TerraformTemplate.Fields.CREATION_TIMESTAMP)
    private long creationTimestamp;
    @Field(TerraformTemplate.Fields.LAST_MODIFICATION_TIMESTAMP)
    @JsonProperty(TerraformTemplate.Fields.LAST_MODIFICATION_TIMESTAMP)
    private long lastModificationTimestamp;
    @Field(TerraformTemplate.Fields.STACK_ID)
    @JsonProperty(TerraformTemplate.Fields.STACK_ID)
    private String stackId;
    @Field(TerraformTemplate.Fields.STACK_CREATION_TIMESTAMP)
    @JsonProperty(TerraformTemplate.Fields.STACK_CREATION_TIMESTAMP)
    private long stackCreationTimestamp;
    @Field(TerraformTemplate.Fields.STACK_LAST_MODIFICATION_TIMESTAMP)
    @JsonProperty(TerraformTemplate.Fields.STACK_LAST_MODIFICATION_TIMESTAMP)
    private long stackLastModificationTimestamp;
    @Field(TerraformTemplate.Fields.METADATA)
    @JsonProperty(TerraformTemplate.Fields.METADATA)
    private Map<String, Object> metadata;
    @Field(TerraformTemplate.Fields.ERROR_MESSAGE)
    @JsonProperty(TerraformTemplate.Fields.ERROR_MESSAGE)
    private String errorMessage;

    public TerraformTemplate() {
        this.templateId = UUID.randomUUID().toString();
        this.creationTimestamp = System.currentTimeMillis();
    }

    public String getTemplateId() {
        return templateId;
    }

    public String getName() {
        return name;
    }

    public TerraformTemplate withName(String name) {
        this.name = name;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public TerraformTemplate withDescription(String description) {
        this.description = description;
        return this;
    }

    public String getTenantName() {
        return tenantName;
    }

    public TerraformTemplate withTenantName(String tenantName) {
        this.tenantName = tenantName;
        return this;
    }

    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    public TerraformTemplate withTenantDisplayName(String tenantDisplayName) {
        this.tenantDisplayName = tenantDisplayName;
        return this;
    }

    public String getCloud() {
        return cloud;
    }

    public TerraformTemplate withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public TemplateStatus getStatus() {
        return status;
    }

    public TerraformTemplate withStatus(TemplateStatus status) {
        this.status = status;
        return this;
    }

    public TemplateFormat getFormat() {
        return format;
    }

    public TerraformTemplate withFormat(TemplateFormat format) {
        this.format = format;
        return this;
    }

    public String getOwner() {
        return owner;
    }

    public TerraformTemplate withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public boolean isMultiStack() {
        return multiStack;
    }

    public TerraformTemplate withMultiStack(boolean multiStack) {
        this.multiStack = multiStack;
        return this;
    }

    public Set<String> getProviders() {
        return providers;
    }

    public TerraformTemplate withProviders(Set<String> providers) {
        this.providers = providers;
        return this;
    }

    public Map<String, TerraformTask> getTasksInProgress() {
        return tasksInProgress;
    }

    public void addTaskInProgress(String taskId, TerraformTask task) {
        tasksInProgress.put(taskId, task);
    }

    public boolean isTaskInProgress(TerraformTask task) {
        return tasksInProgress.containsValue(task);
    }

    public Queue<String> getAutoTaskQueue() {
        return autoTaskQueue;
    }

    public void addTaskToQueue(String task) {
        if (isTaskInQueue(task)) {
            return;
        }
        autoTaskQueue.add(task);
    }

    public boolean isTaskInQueue(String task) {
        return autoTaskQueue.contains(task);
    }

    public String pollTaskFromQueue() {
        return autoTaskQueue.poll();
    }

    public Map<String, TerraformUserVariable> getVariables() {
        return variables;
    }

    public TerraformTemplate withVariables(Map<String, TerraformUserVariable> variables) {
        this.variables = variables;
        return this;
    }

    public Map<String, TerraformTemplateVariable> getTemplateVariables() {
        return templateVariables;
    }

    public TerraformTemplate withTemplateVariables(Map<String, TerraformTemplateVariable> templateVariables) {
        this.templateVariables = templateVariables;
        return this;
    }

    public TerraformTemplateStorageInfo getStorageInfo() {
        return storageInfo;
    }

    public TerraformTemplate withStorageInfo(TerraformTemplateStorageInfo storageInfo) {
        this.storageInfo = storageInfo;
        return this;
    }

    public boolean isSystem() {
        return system;
    }

    public TerraformTemplate withSystem(boolean system) {
        this.system = system;
        return this;
    }

    public long getCreationTimestamp() {
        return creationTimestamp;
    }

    public long getLastModificationTimestamp() {
        return lastModificationTimestamp;
    }

    public TerraformTemplate withLastModificationTimestamp(long lastModificationTimestamp) {
        this.lastModificationTimestamp = lastModificationTimestamp;
        return this;
    }

    public String getStackId() {
        return stackId;
    }

    public TerraformTemplate withStackId(String stackId) {
        this.stackId = stackId;
        return this;
    }

    public long getStackCreationTimestamp() {
        return stackCreationTimestamp;
    }

    public TerraformTemplate withStackCreationTimestamp(long stackCreationTimestamp) {
        this.stackCreationTimestamp = stackCreationTimestamp;
        return this;
    }

    public long getStackLastModificationTimestamp() {
        return stackLastModificationTimestamp;
    }

    public TerraformTemplate withStackLastModificationTimestamp(long stackLastModificationTimestamp) {
        this.stackLastModificationTimestamp = stackLastModificationTimestamp;
        return this;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public TerraformTemplate withMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
        return this;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public TerraformTemplate withErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        return this;
    }

    public String getTemplateFileName() {
        return name + format.getFileExtension();
    }

    public static final class Fields {
        public static final String TEMPLATE_ID = "templateId";
        public static final String NAME = "name";
        public static final String DESCRIPTION = "description";
        public static final String TENANT_NAME = "tenantName";
        public static final String TENANT_DISPLAY_NAME = "tenantDisplayName";
        public static final String CLOUD = "cloud";
        public static final String STATUS = "status";
        public static final String FORMAT = "format";
        public static final String OWNER = "owner";
        public static final String MULTI_STACK = "multiStack";
        public static final String PROVIDERS = "providers";
        public static final String TASKS_IN_PROGRESS = "tasksInProgress";
        public static final String AUTO_TASK_QUEUE = "autoTaskQueue";
        public static final String VARIABLES = "variables";
        public static final String TEMPLATE_VARIABLES = "templateVariables";
        public static final String STORAGE_INFO = "storageInfo";
        public static final String SYSTEM = "system";
        public static final String CREATION_TIMESTAMP = "creationTimestamp";
        public static final String LAST_MODIFICATION_TIMESTAMP = "lastModificationTimestamp";
        public static final String STACK_ID = "stackId";
        public static final String STACK_CREATION_TIMESTAMP = "stackCreationTimestamp";
        public static final String STACK_LAST_MODIFICATION_TIMESTAMP = "stackLastModificationTimestamp";
        public static final String METADATA = "metadata";
        public static final String ERROR_MESSAGE = "errorMessage";

        // metadata
        public static final String METADATA_EXTENSION_NAME = "metadata::extensionName";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
