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

package team.syndicate.entity.schedule;

import io.maestro3.schedule.engine.model.resource.ScheduleResourceLocationInfo;
import team.syndicate.entity.db.schedule.ScheduleResourceType;

public class ScheduleResourceUpdateStatus {

    private final ScheduleResourceType resourceType;
    private final ScheduleResourceLocationInfo resourceLocationInfo;
    private final boolean success;
    private final String message;

    private ScheduleResourceUpdateStatus(ScheduleResourceType resourceType, ScheduleResourceLocationInfo resourceLocationInfo,
                                         boolean success, String message) {
        this.resourceType = resourceType;
        this.resourceLocationInfo = resourceLocationInfo;
        this.success = success;
        this.message = message;
    }

    public static ScheduleResourceUpdateStatus success(ScheduleResourceType resourceType, ScheduleResourceLocationInfo resourceLocationInfo) {
        return new ScheduleResourceUpdateStatus(resourceType, resourceLocationInfo, true, null);
    }

    public static ScheduleResourceUpdateStatus failure(ScheduleResourceType resourceType, ScheduleResourceLocationInfo resourceLocationInfo, String message) {
        return new ScheduleResourceUpdateStatus(resourceType, resourceLocationInfo, false, message);
    }

    public ScheduleResourceType getResourceType() {
        return resourceType;
    }

    public ScheduleResourceLocationInfo getResourceLocationInfo() {
        return resourceLocationInfo;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}
