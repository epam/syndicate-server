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

import io.maestro3.schedule.engine.interfaces.IScheduleResourceService;
import io.maestro3.schedule.engine.model.ScheduleType;
import io.maestro3.schedule.engine.model.resource.ScheduleResourceLocationInfo;
import io.maestro3.schedule.engine.model.task.ScheduleNextExecutionInfo;
import io.maestro3.schedule.engine.resource.IScheduleResourceType;
import io.maestro3.schedule.engine.service.IScheduleAnalyzer;
import io.maestro3.schedule.engine.utils.ScheduleEngineUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.extension.SyndicateExtension;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.schedule.Schedule;
import team.syndicate.entity.db.schedule.ScheduleAction;
import team.syndicate.entity.db.schedule.ScheduleResourceDescriptor;
import team.syndicate.entity.db.schedule.ScheduleResourceType;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.schedule.ScheduleResourceUpdateStatus;
import team.syndicate.entity.schedule.ScheduleSearchCriteria;
import team.syndicate.entity.schedule.params.CreateScheduleParams;
import team.syndicate.entity.schedule.params.DeleteScheduleParams;
import team.syndicate.entity.schedule.params.DescribeScheduleParams;
import team.syndicate.entity.schedule.params.UpdateScheduleSpecifiedResourcesParams;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.exception.api.ServerException;
import team.syndicate.management.schedule.IScheduleManagementService;
import team.syndicate.management.schedule.IScheduleSpecifiedResourcesService;
import team.syndicate.management.schedule.ScheduleValidator;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.IScheduleService;
import team.syndicate.management.service.ISyndicateExtensionService;
import team.syndicate.management.service.ITenantService;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ScheduleManagementService implements IScheduleManagementService {

    private final IScheduleService scheduleService;
    private final ITenantService tenantService;
    private final IRegionService regionService;
    private final ISyndicateExtensionService extensionService;
    private final IScheduleAnalyzer<Schedule> scheduleAnalyzer;
    private final Map<IScheduleResourceType, IScheduleSpecifiedResourcesService<?>> resourceServicesByType;

    @Autowired
    public ScheduleManagementService(IScheduleService scheduleService,
                                     ITenantService tenantService,
                                     IRegionService regionService,
                                     ISyndicateExtensionService extensionService,
                                     IScheduleAnalyzer<Schedule> scheduleAnalyzer,
                                     List<IScheduleSpecifiedResourcesService<?>> resourcesServices) {
        this.scheduleService = scheduleService;
        this.tenantService = tenantService;
        this.regionService = regionService;
        this.extensionService = extensionService;
        this.scheduleAnalyzer = scheduleAnalyzer;
        this.resourceServicesByType = resourcesServices.stream()
                .collect(Collectors.toMap(IScheduleResourceService::getResourceType, Function.identity()));
    }

    @Override
    public Schedule createSchedule(final CreateScheduleParams params) {
        final Schedule schedule;
        if (StringUtils.isNotBlank(params.getExtensionId())) {
            schedule = createExtensionSchedule(params);
        } else {
            schedule = createRegularSchedule(params);
        }
        final String scheduleName = schedule.getName();
        final Optional<Schedule> scheduleFromDb = scheduleService.find(schedule.getTenantName(), scheduleName);
        if (params.isOverwrite()) {
            if (scheduleFromDb.isEmpty()) {
                throw new BadRequestException(String.format("Schedule %s not found in %s tenant in %s cloud",
                        scheduleName, schedule.getTenantDisplayName(), schedule.getCloud()));
            }
            return updateSchedule(schedule, scheduleFromDb.get());
        }

        if (scheduleFromDb.isPresent()) {
            throw new BadRequestException(String.format("Schedule %s already exists in %s tenant in %s cloud",
                    scheduleName, schedule.getTenantDisplayName(), schedule.getCloud()));
        }

        return saveSchedule(schedule);
    }

    private Schedule createExtensionSchedule(final CreateScheduleParams params) {
        final SyndicateExtension syndicateExtension = extensionService.findById(params.getExtensionId())
                .orElseThrow(() -> new ResourceNotFoundException("extension", params.getExtensionId()));
        return ScheduleValidator.validateScheduleConfiguration(params, syndicateExtension);
    }

    private Schedule createRegularSchedule(final CreateScheduleParams params) {
        final Region region = regionService.findByNameOrThrowException(params.getRegionName());
        final Tenant tenant = tenantService.findByDisplayNameAndRegionIdOrThrowException(params.getTenantDisplayName(),
                params.getCloud(), region.getRegionId());
        final Schedule schedule = ScheduleValidator.validateScheduleConfiguration(params, tenant, region);
        Optional.ofNullable(resourceServicesByType.get(schedule.getResourceDescriptor().getResourceType()))
                .ifPresent(resourcesService -> resourcesService.validateResourcesConfiguration(tenant, schedule));
        return schedule;
    }

    private Schedule updateSchedule(final Schedule schedule, final Schedule scheduleFromDb) {
        BadRequestException.checkEqual(schedule.getType(), scheduleFromDb.getType(), "Schedule type can not be changed");
        BadRequestException.checkEqual(schedule.getOwner(), scheduleFromDb.getOwner(), "You can only overwrite your own schedules");
        BadRequestException.checkEqual(schedule.getResourceDescriptor().getResourceType(),
                scheduleFromDb.getResourceDescriptor().getResourceType(), "Schedule resource type can not be changed");
        BadRequestException.checkEqual(schedule.getTaskDescriptor().getTaskType(),
                scheduleFromDb.getTaskDescriptor().getTaskType(), "Schedule task descriptor type can not be changed");
        scheduleFromDb.withDescription(schedule.getDescription())
                .withTaskDescriptor(schedule.getTaskDescriptor())
                .withResourceDescriptor(schedule.getResourceDescriptor());
        scheduleAnalyzer.processRemoveSchedule(Converter.Schedule.convert(scheduleFromDb));
        return saveSchedule(schedule);
    }

    private Schedule saveSchedule(final Schedule schedule) {
        updateNextExecution(schedule);
        scheduleService.save(schedule);
        scheduleAnalyzer.processCreateSchedule(Converter.Schedule.convert(schedule));
        return schedule;
    }

    private void updateNextExecution(final Schedule schedule) {
        ScheduleNextExecutionInfo nextRunInfo = ScheduleEngineUtils.getNextRunInfo(Converter.Schedule.convert(schedule));
        schedule.withNextRunMillis(nextRunInfo.getNextRun())
                .withNextAction((ScheduleAction) nextRunInfo.getNextAction());
    }

    @Override
    public Collection<Schedule> listSchedules(final DescribeScheduleParams params) {
        final Tenant tenant = tenantService.findByDisplayNameOrThrowException(params.getTenantDisplayName(), params.getCloud());
        final ScheduleSearchCriteria searchCriteria = new ScheduleSearchCriteria();
        if (StringUtils.isNotBlank(params.getRegionName())) {
            final String regionName = params.getRegionName();
            if (tenant.getTenantRegionByName(regionName).isEmpty()) {
                throw new IllegalStateException(String.format("Tenant %s is not activated in %s region",
                        tenant.getDisplayName(), regionName));
            }
            searchCriteria.byRegionName(regionName);
        }
        if (StringUtils.isNotBlank(params.getScheduleTypeName())) {
            final ScheduleType scheduleType = Optional.ofNullable(Converter.Schedule.convert(params.getScheduleTypeName()))
                    .orElseThrow(() -> new BadRequestException("Unknown schedule type: " + params.getScheduleTypeName()));
            searchCriteria.byScheduleType(scheduleType);
        }
        return scheduleService.find(tenant, searchCriteria);
    }

    @Override
    public void deleteSchedule(final DeleteScheduleParams params) {
        final String scheduleTenantName;
        if (StringUtils.isNotBlank(params.getExtensionId())) {
            scheduleTenantName = params.getExtensionId();
        } else {
            final Region region = regionService.findByNameOrThrowException(params.getRegionName());
            final Tenant tenant = tenantService.findByDisplayNameAndRegionIdOrThrowException(
                    params.getTenantDisplayName(), region.getCloud(), region.getRegionId());
            scheduleTenantName = tenant.getName();
        }
        final Schedule schedule = scheduleService.find(scheduleTenantName, params.getScheduleName())
                .orElseThrow(() -> new ResourceNotFoundException("Schedule", params.getScheduleName()));
        scheduleAnalyzer.processRemoveSchedule(Converter.Schedule.convert(schedule));
        scheduleService.delete(schedule);
    }

    @Override
    public Collection<ScheduleResourceUpdateStatus> updateSpecifiedResources(final UpdateScheduleSpecifiedResourcesParams params) {
        final Region region = regionService.findByNameOrThrowException(params.getRegionName());
        final Tenant tenant = tenantService.findByDisplayNameAndRegionIdOrThrowException(params.getTenantDisplayName(),
                params.getCloud(), region.getRegionId());
        final Schedule schedule = scheduleService.find(tenant.getName(), params.getScheduleName())
                .orElseThrow(() -> new ResourceNotFoundException("Schedule", params.getScheduleName()));
        final ScheduleResourceType resourceType = getResourceType(params, schedule);
        final IScheduleSpecifiedResourcesService<?> specifiedResourcesService = Optional.ofNullable(resourceServicesByType.get(resourceType))
                .orElseThrow(() -> new ServerException("Schedule specified resources service not found for resource type: " + resourceType));
        final Collection<ScheduleResourceUpdateStatus> resourceUpdateStatuses = specifiedResourcesService.getResourceUpdateStatuses(
                tenant, schedule, params.getResourceIds(), params.getAction());
        final Collection<ScheduleResourceLocationInfo> successInfos = resourceUpdateStatuses.stream()
                .filter(ScheduleResourceUpdateStatus::isSuccess)
                .map(ScheduleResourceUpdateStatus::getResourceLocationInfo)
                .toList();
        if (CollectionUtils.isNotEmpty(successInfos)) {
            final ScheduleResourceDescriptor resourceDescriptor = params.getAction().updateResourceDescriptor(
                    schedule.getResourceDescriptor(), successInfos);
            scheduleAnalyzer.processRemoveSchedule(Converter.Schedule.convert(schedule));
            schedule.withResourceDescriptor(resourceDescriptor);
            saveSchedule(schedule);
        }
        return resourceUpdateStatuses;
    }

    private ScheduleResourceType getResourceType(final UpdateScheduleSpecifiedResourcesParams params, final Schedule schedule) {
        if (schedule.getType() != ScheduleType.SPECIFIED_RESOURCES) {
            throw new ServerException(String.format("Schedule %s is not a %s type schedule", schedule.getDisplayName(), ScheduleType.SPECIFIED_RESOURCES));
        }
        final ScheduleResourceDescriptor resourceDescriptor = schedule.getResourceDescriptor();
        final ScheduleResourceType resourceType = resourceDescriptor.getResourceType();
        if (resourceType != params.getResourceType()) {
            throw new ServerException(String.format("Schedule %s manages %s type resources", schedule.getDisplayName(), resourceType));
        }
        return resourceType;
    }
}
