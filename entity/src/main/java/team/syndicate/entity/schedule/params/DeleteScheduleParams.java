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

public class DeleteScheduleParams {

    private final String tenantDisplayName;
    private final String regionName;
    private final String extensionId;
    private final String scheduleName;

    public DeleteScheduleParams(String tenantDisplayName, String regionName, String scheduleName) {
        this.tenantDisplayName = tenantDisplayName;
        this.regionName = regionName;
        this.extensionId = null;
        this.scheduleName = scheduleName;
    }

    public DeleteScheduleParams(String extensionId, String scheduleName) {
        this.tenantDisplayName = null;
        this.regionName = null;
        this.extensionId = extensionId;
        this.scheduleName = scheduleName;
    }

    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    public String getRegionName() {
        return regionName;
    }

    public String getExtensionId() {
        return extensionId;
    }

    public String getScheduleName() {
        return scheduleName;
    }
}
