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

import team.syndicate.entity.db.schedule.ScheduleResourceType;
import team.syndicate.entity.schedule.UpdateScheduleSpecifiedResourcesAction;

import java.util.Set;

public class UpdateScheduleSpecifiedResourcesParams {

    private String cloud;
    private String tenantDisplayName;
    private String regionName;
    private String scheduleName;
    private ScheduleResourceType resourceType;
    private Set<String> resourceIds;
    private UpdateScheduleSpecifiedResourcesAction action;

    public String getCloud() {
        return cloud;
    }

    public UpdateScheduleSpecifiedResourcesParams withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    public UpdateScheduleSpecifiedResourcesParams withTenantDisplayName(String tenantDisplayName) {
        this.tenantDisplayName = tenantDisplayName;
        return this;
    }

    public String getRegionName() {
        return regionName;
    }

    public UpdateScheduleSpecifiedResourcesParams withRegionName(String regionName) {
        this.regionName = regionName;
        return this;
    }

    public String getScheduleName() {
        return scheduleName;
    }

    public UpdateScheduleSpecifiedResourcesParams withScheduleName(String scheduleName) {
        this.scheduleName = scheduleName;
        return this;
    }

    public ScheduleResourceType getResourceType() {
        return resourceType;
    }

    public UpdateScheduleSpecifiedResourcesParams withResourceType(ScheduleResourceType resourceType) {
        this.resourceType = resourceType;
        return this;
    }

    public Set<String> getResourceIds() {
        return resourceIds;
    }

    public UpdateScheduleSpecifiedResourcesParams withResourceIds(Set<String> resourceIds) {
        this.resourceIds = resourceIds;
        return this;
    }

    public UpdateScheduleSpecifiedResourcesAction getAction() {
        return action;
    }

    public UpdateScheduleSpecifiedResourcesParams withAction(UpdateScheduleSpecifiedResourcesAction action) {
        this.action = action;
        return this;
    }

}
