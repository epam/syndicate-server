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

public class CadfExtensionScheduleData {

    private String extensionId;
    private String scheduleName;
    private String cron;
    private String secondCron;
    private Long nextRun;
    private String description;
    private String action;
    private String secondAction;
    private String type;
    private String owner;
    private String resourceType;
    private String resourceId;
    private boolean periodical;

    public String getExtensionId() {
        return extensionId;
    }

    public CadfExtensionScheduleData withExtensionId(String extensionId) {
        this.extensionId = extensionId;
        return this;
    }

    public String getScheduleName() {
        return scheduleName;
    }

    public CadfExtensionScheduleData withScheduleName(String scheduleName) {
        this.scheduleName = scheduleName;
        return this;
    }

    public String getCron() {
        return cron;
    }

    public CadfExtensionScheduleData withCron(String cron) {
        this.cron = cron;
        return this;
    }

    public String getSecondCron() {
        return secondCron;
    }

    public CadfExtensionScheduleData withSecondCron(String secondCron) {
        this.secondCron = secondCron;
        return this;
    }

    public Long getNextRun() {
        return nextRun;
    }

    public CadfExtensionScheduleData withNextRun(Long nextRun) {
        this.nextRun = nextRun;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public CadfExtensionScheduleData withDescription(String description) {
        this.description = description;
        return this;
    }

    public String getAction() {
        return action;
    }

    public CadfExtensionScheduleData withAction(String action) {
        this.action = action;
        return this;
    }

    public String getSecondAction() {
        return secondAction;
    }

    public CadfExtensionScheduleData withSecondAction(String secondAction) {
        this.secondAction = secondAction;
        return this;
    }

    public String getType() {
        return type;
    }

    public CadfExtensionScheduleData withType(String type) {
        this.type = type;
        return this;
    }

    public String getOwner() {
        return owner;
    }

    public CadfExtensionScheduleData withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public String getResourceType() {
        return resourceType;
    }

    public CadfExtensionScheduleData withResourceType(String resourceType) {
        this.resourceType = resourceType;
        return this;
    }

    public String getResourceId() {
        return resourceId;
    }

    public CadfExtensionScheduleData withResourceId(String resourceId) {
        this.resourceId = resourceId;
        return this;
    }

    public boolean isPeriodical() {
        return periodical;
    }

    public CadfExtensionScheduleData withPeriodical(boolean periodical) {
        this.periodical = periodical;
        return this;
    }
}
