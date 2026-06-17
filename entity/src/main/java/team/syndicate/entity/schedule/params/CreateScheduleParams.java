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

package team.syndicate.entity.schedule.params;

import team.syndicate.entity.schedule.ExtensionScheduleResourceInfo;

import java.util.Set;

public class CreateScheduleParams {

    private String tenantDisplayName;
    private String regionName;
    private String cloud;
    private String extensionId;
    private String name;
    private String cron;
    private String secondCron;
    private Long nextRun;
    private String description;
    private String action;
    private String secondAction;
    private String type;
    private String owner;
    private ScheduleResourceTag tag;
    private Set<String> instances;
    private String serviceEntryId;
    private ExtensionScheduleResourceInfo extensionScheduleResourceInfo;
    private boolean periodical;
    private boolean overwrite;
    private boolean publicCreation;

    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    public CreateScheduleParams withTenantDisplayName(String tenantDisplayName) {
        this.tenantDisplayName = tenantDisplayName;
        return this;
    }

    public String getRegionName() {
        return regionName;
    }

    public CreateScheduleParams withRegionName(String regionName) {
        this.regionName = regionName;
        return this;
    }

    public String getCloud() {
        return cloud;
    }

    public CreateScheduleParams withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public String getExtensionId() {
        return extensionId;
    }

    public CreateScheduleParams withExtensionId(String extensionId) {
        this.extensionId = extensionId;
        return this;
    }

    public String getName() {
        return name;
    }

    public CreateScheduleParams withName(String name) {
        this.name = name;
        return this;
    }

    public String getCron() {
        return cron;
    }

    public CreateScheduleParams withCron(String cron) {
        this.cron = cron;
        return this;
    }

    public String getSecondCron() {
        return secondCron;
    }

    public CreateScheduleParams withSecondCron(String secondCron) {
        this.secondCron = secondCron;
        return this;
    }

    public Long getNextRun() {
        return nextRun;
    }

    public CreateScheduleParams withNextRun(Long nextRun) {
        this.nextRun = nextRun;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public CreateScheduleParams withDescription(String description) {
        this.description = description;
        return this;
    }

    public String getAction() {
        return action;
    }

    public CreateScheduleParams withAction(String action) {
        this.action = action;
        return this;
    }

    public String getSecondAction() {
        return secondAction;
    }

    public CreateScheduleParams withSecondAction(String secondAction) {
        this.secondAction = secondAction;
        return this;
    }

    public String getType() {
        return type;
    }

    public CreateScheduleParams withType(String type) {
        this.type = type;
        return this;
    }

    public String getOwner() {
        return owner;
    }

    public CreateScheduleParams withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public ScheduleResourceTag getTag() {
        return tag;
    }

    public CreateScheduleParams withTag(ScheduleResourceTag tag) {
        this.tag = tag;
        return this;
    }

    public Set<String> getInstances() {
        return instances;
    }

    public CreateScheduleParams withInstances(Set<String> instances) {
        this.instances = instances;
        return this;
    }

    public String getServiceEntryId() {
        return serviceEntryId;
    }

    public CreateScheduleParams withServiceEntryId(String serviceEntryId) {
        this.serviceEntryId = serviceEntryId;
        return this;
    }

    public ExtensionScheduleResourceInfo getExtensionScheduleResourceInfo() {
        return extensionScheduleResourceInfo;
    }

    public CreateScheduleParams withExtensionScheduleResourceInfo(ExtensionScheduleResourceInfo extensionScheduleResourceInfo) {
        this.extensionScheduleResourceInfo = extensionScheduleResourceInfo;
        return this;
    }

    public boolean isPeriodical() {
        return periodical;
    }

    public CreateScheduleParams withPeriodical(boolean periodical) {
        this.periodical = periodical;
        return this;
    }

    public boolean isOverwrite() {
        return overwrite;
    }

    public CreateScheduleParams withOverwrite(boolean overwrite) {
        this.overwrite = overwrite;
        return this;
    }

    public boolean isPublicCreation() {
        return publicCreation;
    }

    public CreateScheduleParams withPublicCreation(boolean publicCreation) {
        this.publicCreation = publicCreation;
        return this;
    }

    public static class ScheduleResourceTag {
        private String key;
        private String value;

        public String getKey() {
            return key;
        }

        public ScheduleResourceTag withKey(String key) {
            this.key = key;
            return this;
        }

        public String getValue() {
            return value;
        }

        public ScheduleResourceTag withValue(String value) {
            this.value = value;
            return this;
        }
    }
}
