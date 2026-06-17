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

package team.syndicate.entity.db.schedule;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.maestro3.schedule.engine.model.ScheduleType;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;

import java.util.UUID;

@Document(collection = "Schedules")
public class Schedule implements DbEntity {

    @Id
    private String id;
    @Field(Fields.TENANT_NAME)
    @JsonProperty(Fields.TENANT_NAME)
    private String tenantName;
    @Field(Fields.TENANT_DISPLAY_NAME)
    @JsonProperty(Fields.TENANT_DISPLAY_NAME)
    private String tenantDisplayName;
    @Field(Fields.REGION_NAME)
    @JsonProperty(Fields.REGION_NAME)
    private String regionName;
    @Field(Fields.CLOUD)
    @JsonProperty(Fields.CLOUD)
    private String cloud;
    @Field(Fields.NAME)
    @JsonProperty(Fields.NAME)
    private String name;
    @Field(Fields.DISPLAY_NAME)
    @JsonProperty(Fields.DISPLAY_NAME)
    private String displayName; // todo delete maybe
    @Field(Fields.DESCRIPTION)
    @JsonProperty(Fields.DESCRIPTION)
    private String description;
    @Field(Fields.TASK_DESCRIPTOR)
    @JsonProperty(Fields.TASK_DESCRIPTOR)
    private ScheduleTaskDescriptor taskDescriptor;
    @Field(Fields.TYPE)
    @JsonProperty(Fields.TYPE)
    private ScheduleType type;
    @Field(Fields.OWNER)
    @JsonProperty(Fields.OWNER)
    private String owner;
    @Field(Fields.NEXT_RUN_MILLIS)
    @JsonProperty(Fields.NEXT_RUN_MILLIS)
    private Long nextRunMillis;
    @Field(Fields.NEXT_ACTION)
    @JsonProperty(Fields.NEXT_ACTION)
    private ScheduleAction nextAction;
    @Field(Fields.LAST_RUN_MILLIS)
    @JsonProperty(Fields.LAST_RUN_MILLIS)
    private Long lastRunMillis;
    @Field(Fields.EXECUTION_JOB_ID)
    @JsonProperty(Fields.EXECUTION_JOB_ID)
    private String executionJobId;
    @Field(Fields.BLANK_EXECUTION_COUNT)
    @JsonProperty(Fields.BLANK_EXECUTION_COUNT)
    private int blankExecutionCount;
    @Field(Fields.EMPTY)
    @JsonProperty(Fields.EMPTY)
    private boolean empty;
    @Field(Fields.RESOURCE_DESCRIPTOR)
    @JsonProperty(Fields.RESOURCE_DESCRIPTOR)
    private ScheduleResourceDescriptor resourceDescriptor;

    public Schedule() {
        this.id = UUID.randomUUID().toString();
    }

    public String getId() {
        return id;
    }

    public String getTenantName() {
        return tenantName;
    }

    public Schedule withTenantName(String tenantName) {
        this.tenantName = tenantName;
        return this;
    }

    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    public Schedule withTenantDisplayName(String tenantDisplayName) {
        this.tenantDisplayName = tenantDisplayName;
        return this;
    }

    public String getRegionName() {
        return regionName;
    }

    public Schedule withRegionName(String regionName) {
        this.regionName = regionName;
        return this;
    }

    public String getCloud() {
        return cloud;
    }

    public Schedule withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public String getName() {
        return name;
    }

    public Schedule withName(String name) {
        this.name = name;
        return this;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Schedule withDisplayName(String displayName) {
        this.displayName = displayName;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public Schedule withDescription(String description) {
        this.description = description;
        return this;
    }

    public ScheduleTaskDescriptor getTaskDescriptor() {
        return taskDescriptor;
    }

    public Schedule withTaskDescriptor(ScheduleTaskDescriptor taskDescriptor) {
        this.taskDescriptor = taskDescriptor;
        return this;
    }

    public ScheduleType getType() {
        return type;
    }

    public Schedule withType(ScheduleType type) {
        this.type = type;
        return this;
    }

    public String getOwner() {
        return owner;
    }

    public Schedule withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public Long getNextRunMillis() {
        return nextRunMillis;
    }

    public Schedule withNextRunMillis(Long nextRunMillis) {
        this.nextRunMillis = nextRunMillis;
        return this;
    }

    public ScheduleAction getNextAction() {
        return nextAction;
    }

    public Schedule withNextAction(ScheduleAction nextAction) {
        this.nextAction = nextAction;
        return this;
    }

    public Long getLastRunMillis() {
        return lastRunMillis;
    }

    public Schedule withLastRunMillis(Long lastRunMillis) {
        this.lastRunMillis = lastRunMillis;
        return this;
    }

    public String getExecutionJobId() {
        return executionJobId;
    }

    public Schedule withExecutionJobId(String executionJobId) {
        this.executionJobId = executionJobId;
        return this;
    }

    public int getBlankExecutionCount() {
        return blankExecutionCount;
    }

    public Schedule withBlankExecutionCount(int blankExecutionCount) {
        this.blankExecutionCount = blankExecutionCount;
        return this;
    }

    public Schedule incrementBlankExecutionCount() {
        this.blankExecutionCount++;
        return this;
    }

    public boolean isEmpty() {
        return empty;
    }

    public Schedule withEmpty(boolean empty) {
        this.empty = empty;
        return this;
    }

    public ScheduleResourceDescriptor getResourceDescriptor() {
        return resourceDescriptor;
    }

    public Schedule withResourceDescriptor(ScheduleResourceDescriptor resourceDescriptor) {
        this.resourceDescriptor = resourceDescriptor;
        return this;
    }

    public static final class Fields {
        public static final String ID = "id";
        public static final String TENANT_NAME = "tenantName";
        public static final String TENANT_DISPLAY_NAME = "tenantDisplayName";
        public static final String REGION_NAME = "regionName";
        public static final String CLOUD = "cloud";
        public static final String NAME = "name";
        public static final String DISPLAY_NAME = "displayName";
        public static final String DESCRIPTION = "description";
        public static final String TASK_DESCRIPTOR = "taskDescriptor";
        public static final String TYPE = "type";
        public static final String OWNER = "owner";
        public static final String NEXT_RUN_MILLIS = "nextRunMillis";
        public static final String NEXT_ACTION = "nextAction";
        public static final String LAST_RUN_MILLIS = "lastRunMillis";
        public static final String EXECUTION_JOB_ID = "executionJobId";
        public static final String BLANK_EXECUTION_COUNT = "blankExecutionCount";
        public static final String EMPTY = "empty";
        public static final String RESOURCE_DESCRIPTOR = "resourceDescriptor";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
