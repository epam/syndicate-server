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

public class DescribeScheduleParams {

    private final String cloud;
    private final String tenantDisplayName;
    private String regionName;
    private String scheduleTypeName;

    public DescribeScheduleParams(String cloud, String tenantDisplayName) {
        this.cloud = cloud;
        this.tenantDisplayName = tenantDisplayName;
    }

    public String getCloud() {
        return cloud;
    }

    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    public String getRegionName() {
        return regionName;
    }

    public DescribeScheduleParams withRegionName(String regionName) {
        this.regionName = regionName;
        return this;
    }

    public String getScheduleTypeName() {
        return scheduleTypeName;
    }

    public DescribeScheduleParams withScheduleTypeName(String scheduleTypeName) {
        this.scheduleTypeName = scheduleTypeName;
        return this;
    }
}
