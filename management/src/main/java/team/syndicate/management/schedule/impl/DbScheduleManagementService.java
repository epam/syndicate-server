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

package team.syndicate.management.schedule.impl;

import io.maestro3.schedule.engine.interfaces.IDbScheduleManagementService;
import io.maestro3.schedule.engine.model.ScheduleEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.schedule.Schedule;
import team.syndicate.entity.db.schedule.ScheduleAction;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.service.IScheduleService;
import team.syndicate.utils.CollectionUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DbScheduleManagementService implements IDbScheduleManagementService<Schedule> {

    private final IScheduleService scheduleService;

    @Autowired
    public DbScheduleManagementService(IScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @Override
    public void removeSchedule(final String tenantName, final String scheduleName) {
        scheduleService.delete(tenantName, scheduleName);
    }

    @Override
    public Collection<ScheduleEntity<?>> getSchedulesByTenantAndRegion(final ScheduleEntity<?> scheduleEntity) {
        return scheduleService.findByTenantNameAndRegionName(scheduleEntity.getTenantName(), scheduleEntity.getRegionName())
                .stream()
                .map(Converter.Schedule::convert)
                .collect(Collectors.toList());
    }

    @Override
    public Collection<ScheduleEntity<Schedule>> getPossiblyOverriddenSchedules(final ScheduleEntity<Schedule> scheduleEntity) {
        return scheduleService.getPossiblyOverriddenSchedules(
                        scheduleEntity.getTenantName(), scheduleEntity.getRegionName(), scheduleEntity.getResourceType())
                .stream()
                .map(Converter.Schedule::convert)
                .toList();
    }

    @Override
    public Collection<ScheduleEntity<Schedule>> getPotentialSchedulesToOverride(final Collection<ScheduleEntity<Schedule>> schedulesToCreate) {
        if (CollectionUtils.isEmpty(schedulesToCreate)) {
            return Collections.emptyList();
        }

        final List<Schedule> newSchedules = schedulesToCreate.stream()
                .map(ScheduleEntity::getOriginalSchedule)
                .toList();
        return scheduleService.getPotentialSchedulesToOverride(newSchedules).stream()
                .map(Converter.Schedule::convert)
                .toList();
    }

    @Override
    public void setExecutionJobId(final ScheduleEntity<Schedule> scheduleEntity, final String executionJobId) {
        final Schedule originalSchedule = scheduleEntity.getOriginalSchedule();
        originalSchedule.withExecutionJobId(executionJobId);
        scheduleEntity.withExecutionJobId(executionJobId);
        scheduleService.updateSchedule(originalSchedule, Collections.singletonMap(Schedule.Fields.EXECUTION_JOB_ID, executionJobId));
    }

    @Override
    public void removeExecutionJobId(ScheduleEntity<Schedule> scheduleEntity) {
        final Schedule originalSchedule = scheduleEntity.getOriginalSchedule();
        originalSchedule.withExecutionJobId(null);
        scheduleEntity.withExecutionJobId(null);
        scheduleService.updateSchedule(originalSchedule, Collections.singletonMap(Schedule.Fields.EXECUTION_JOB_ID, null));
    }

    @Override
    public void removeEmptyMark(ScheduleEntity<Schedule> scheduleEntity) {
        final Schedule originalSchedule = scheduleEntity.getOriginalSchedule();
        originalSchedule.withEmpty(false)
                .withBlankExecutionCount(0);
        scheduleEntity.withEmpty(false);
        scheduleEntity.withBlankExecutionCount(0);
        scheduleService.updateSchedule(originalSchedule, Map.of(
                Schedule.Fields.EMPTY, false,
                Schedule.Fields.BLANK_EXECUTION_COUNT, 0));
    }

    @Override
    public void markAsEmpty(ScheduleEntity<Schedule> scheduleEntity) {
        final Schedule originalSchedule = scheduleEntity.getOriginalSchedule();
        originalSchedule.withEmpty(true)
                .incrementBlankExecutionCount();
        scheduleEntity.withEmpty(true);
        scheduleEntity.withBlankExecutionCount(originalSchedule.getBlankExecutionCount());
        scheduleService.updateSchedule(originalSchedule, Map.of(
                Schedule.Fields.EMPTY, true,
                Schedule.Fields.BLANK_EXECUTION_COUNT, originalSchedule.getBlankExecutionCount()));
    }

    @Override
    public void updateNextExecution(ScheduleEntity<Schedule> scheduleEntity) {
        final Schedule originalSchedule = scheduleEntity.getOriginalSchedule();
        originalSchedule.withNextRunMillis(scheduleEntity.getNextRun())
                .withLastRunMillis(scheduleEntity.getLastRun())
                .withNextAction((ScheduleAction) scheduleEntity.getNextAction());
        scheduleService.updateSchedule(originalSchedule, Map.of(
                Schedule.Fields.NEXT_RUN_MILLIS, scheduleEntity.getNextRun(),
                Schedule.Fields.LAST_RUN_MILLIS, scheduleEntity.getLastRun(),
                Schedule.Fields.NEXT_ACTION, scheduleEntity.getNextAction()));
    }
}
