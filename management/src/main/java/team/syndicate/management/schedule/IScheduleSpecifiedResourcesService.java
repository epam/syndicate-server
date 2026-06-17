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

import io.maestro3.schedule.engine.interfaces.IScheduleResourceService;
import io.maestro3.schedule.engine.model.resource.IScheduleResource;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.schedule.Schedule;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.schedule.ScheduleResourceUpdateStatus;
import team.syndicate.entity.schedule.UpdateScheduleSpecifiedResourcesAction;

import java.util.Collection;
import java.util.Set;

public interface IScheduleSpecifiedResourcesService<RESOURCE extends IScheduleResource> extends IScheduleResourceService<Tenant, Region, RESOURCE> {

    Collection<ScheduleResourceUpdateStatus> getResourceUpdateStatuses(Tenant tenant,
                                                                       Schedule schedule,
                                                                       Set<String> resourceIds,
                                                                       UpdateScheduleSpecifiedResourcesAction action);

    void validateResourcesConfiguration(Tenant tenant, Schedule schedule);
}
