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

package team.syndicate.management.schedule;

import team.syndicate.entity.db.schedule.Schedule;
import team.syndicate.entity.schedule.ScheduleResourceUpdateStatus;
import team.syndicate.entity.schedule.params.CreateScheduleParams;
import team.syndicate.entity.schedule.params.DeleteScheduleParams;
import team.syndicate.entity.schedule.params.DescribeScheduleParams;
import team.syndicate.entity.schedule.params.UpdateScheduleSpecifiedResourcesParams;

import java.util.Collection;

public interface IScheduleManagementService {
    Schedule createSchedule(CreateScheduleParams params);

    Collection<Schedule> listSchedules(DescribeScheduleParams params);

    void deleteSchedule(DeleteScheduleParams params);

    Collection<ScheduleResourceUpdateStatus> updateSpecifiedResources(UpdateScheduleSpecifiedResourcesParams params);
}
