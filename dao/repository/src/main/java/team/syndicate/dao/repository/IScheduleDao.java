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

package team.syndicate.dao.repository;

import team.syndicate.entity.db.schedule.Schedule;
import team.syndicate.entity.schedule.ScheduleSearchCriteria;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface IScheduleDao {

    Schedule save(Schedule schedule);

    void delete(Schedule schedule);

    void delete(String tenantName, String scheduleName);

    Optional<Schedule> find(String tenantName, String scheduleName);

    Collection<Schedule> findByTenantNameAndRegionName(String tenantName, String regionName);

    Collection<Schedule> getPossiblyOverriddenSchedules(String tenantName,
                                                        String regionName,
                                                        String resourceType,
                                                        Set<String> mostPrioritizedScheduleTypes);

    Collection<Schedule> getPotentialSchedulesToOverride(Map<String, Set<String>> locationsMap,
                                                         Set<String> mostPrioritizedScheduleTypes);

    void updateSchedule(String scheduleId, Map<String, Object> fieldsToUpdate);

    Collection<Schedule> find(String tenantName, ScheduleSearchCriteria searchCriteria);
}
