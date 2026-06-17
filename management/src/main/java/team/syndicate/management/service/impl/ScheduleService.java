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

package team.syndicate.management.service.impl;

import io.maestro3.schedule.engine.model.ScheduleType;
import io.maestro3.schedule.engine.resource.IScheduleResourceType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.dao.repository.IScheduleDao;
import team.syndicate.entity.db.schedule.Schedule;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.schedule.ScheduleSearchCriteria;
import team.syndicate.management.service.IScheduleService;
import team.syndicate.utils.Asserts;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ScheduleService implements IScheduleService {

    private static final Set<String> MOST_PRIORITIZED_TYPES = Arrays.stream(ScheduleType.values())
            .filter(ScheduleType::isMostPrioritized)
            .map(Enum::name)
            .collect(Collectors.toSet());

    private final IScheduleDao scheduleDao;

    @Autowired
    public ScheduleService(IScheduleDao scheduleDao) {
        this.scheduleDao = scheduleDao;
    }

    @Override
    public void save(final Schedule schedule) {
        Asserts.notNull(schedule, "schedule");
        scheduleDao.save(schedule);
    }

    @Override
    public void delete(final Schedule schedule) {
        Asserts.notNull(schedule, "schedule");
        scheduleDao.delete(schedule);
    }

    @Override
    public void delete(final String tenantName, final String scheduleName) {
        Asserts.notBlank(tenantName, "tenantName");
        Asserts.notBlank(scheduleName, "scheduleName");
        scheduleDao.delete(tenantName, scheduleName);
    }

    @Override
    public Optional<Schedule> find(final String tenantName, final String scheduleName) {
        Asserts.notBlank(tenantName, "tenantName");
        Asserts.notBlank(scheduleName, "scheduleName");
        return scheduleDao.find(tenantName, scheduleName);
    }

    @Override
    public Collection<Schedule> findByTenantNameAndRegionName(final String tenantName, final String regionName) {
        Asserts.notBlank(tenantName, "tenantName");
        Asserts.notBlank(regionName, "regionName");
        return scheduleDao.findByTenantNameAndRegionName(tenantName, regionName);
    }

    @Override
    public Collection<Schedule> getPossiblyOverriddenSchedules(final String tenantName,
                                                               final String regionName,
                                                               final IScheduleResourceType resourceType) {
        Asserts.notBlank(tenantName, "tenantName");
        Asserts.notBlank(regionName, "regionName");
        Asserts.notNull(resourceType, "resourceType");
        return scheduleDao.getPossiblyOverriddenSchedules(tenantName, regionName,
                resourceType.getResourceTypeId(), MOST_PRIORITIZED_TYPES);
    }

    @Override
    public Collection<Schedule> getPotentialSchedulesToOverride(final Collection<Schedule> schedulesToCreate) {
        Asserts.notEmpty(schedulesToCreate, "schedulesToCreate");
        final Map<String, Set<String>> locationsMap = schedulesToCreate.stream()
                .collect(Collectors.groupingBy(Schedule::getTenantName, Collectors.mapping(Schedule::getRegionName, Collectors.toSet())));
        return scheduleDao.getPotentialSchedulesToOverride(locationsMap, MOST_PRIORITIZED_TYPES);
    }

    @Override
    public void updateSchedule(final Schedule schedule, final Map<String, Object> fieldsToUpdate) {
        Asserts.notNull(schedule, "schedule");
        Asserts.notBlank(schedule.getId(), "schedule.id");
        Asserts.notEmpty(fieldsToUpdate, "fieldsToUpdate");
        scheduleDao.updateSchedule(schedule.getId(), fieldsToUpdate);
    }

    @Override
    public Collection<Schedule> find(final Tenant tenant, final ScheduleSearchCriteria searchCriteria) {
        Asserts.notNull(tenant, "tenant");
        Asserts.notNull(searchCriteria, "searchCriteria");
        return scheduleDao.find(tenant.getName(), searchCriteria);
    }
}
