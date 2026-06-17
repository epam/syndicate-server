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

package team.syndicate.integration.processor.impl.schedule;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.request.instance.ScheduleRemoveInstancesRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.schedule.UpdateScheduleSpecifiedResourcesAction;
import team.syndicate.management.schedule.IScheduleManagementService;

@Component
public class ScheduleRemoveInstancesProcessor extends AbstractScheduleUpdateInstancesProcessor<ScheduleRemoveInstancesRequest> {

    @Autowired
    public ScheduleRemoveInstancesProcessor(IScheduleManagementService scheduleManagementService) {
        super(ScheduleRemoveInstancesRequest.class, scheduleManagementService);
    }

    @Override
    public ActionType getActionType() {
        return ActionType.SCHEDULE_REMOVE_INSTANCES;
    }

    @Override
    protected UpdateScheduleSpecifiedResourcesAction getAction() {
        return UpdateScheduleSpecifiedResourcesAction.REMOVE;
    }
}
