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

package team.syndicate.management.schedule.instance;

import io.maestro3.schedule.engine.model.ScheduleEntity;
import io.maestro3.schedule.engine.model.resource.ScheduleResourceLocationInfo;
import io.maestro3.schedule.engine.model.task.IScheduleAction;
import io.maestro3.schedule.engine.resource.IScheduleResourceType;
import io.maestro3.sdk.v3.model.instance.SdkInstanceState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.instance.Instance;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.schedule.Schedule;
import team.syndicate.entity.db.schedule.ScheduleAction;
import team.syndicate.entity.db.schedule.ScheduleResourceDescriptor;
import team.syndicate.entity.db.schedule.ScheduleResourceSelectionType;
import team.syndicate.entity.db.schedule.ScheduleResourceType;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.instance.InstanceSearchCriteria;
import team.syndicate.entity.schedule.ScheduleResourceUpdateStatus;
import team.syndicate.entity.schedule.UpdateScheduleSpecifiedResourcesAction;
import team.syndicate.management.exception.api.ServerException;
import team.syndicate.management.exception.schedule.InvalidScheduleConfigurationException;
import team.syndicate.management.schedule.IScheduleSpecifiedResourcesService;
import team.syndicate.management.service.IInstanceService;
import team.syndicate.utils.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class ScheduleInstanceResourceService implements IScheduleSpecifiedResourcesService<ScheduleInstance> {

    private static final Logger LOG = LoggerFactory.getLogger(ScheduleInstanceResourceService.class);

    private static final Map<IScheduleAction, Set<String>> ALLOWED_INSTANCE_STATES_FOR_SCHEDULE_ACTION = Map.of(
            ScheduleAction.STOP, Collections.singleton(SdkInstanceState.RUNNING.name()),
            ScheduleAction.START, Collections.singleton(SdkInstanceState.STOPPED.name()),
            ScheduleAction.DESTROY, EnumSet.complementOf(EnumSet.of(SdkInstanceState.TERMINATED, SdkInstanceState.MISSING))
                    .stream().map(Enum::name).collect(Collectors.toSet())
    );
    private static final Set<String> ERROR_SCHEDULE_INSTANCE_STATES = Stream.of(
                    SdkInstanceState.ERROR, SdkInstanceState.TERMINATED, SdkInstanceState.SHUTTING_DOWN)
            .map(Enum::name)
            .collect(Collectors.toSet());

    private final IInstanceService instanceService;

    @Autowired
    public ScheduleInstanceResourceService(IInstanceService instanceService) {
        this.instanceService = instanceService;
    }

    @Override
    public Collection<ScheduleInstance> getResources(final Tenant tenant,
                                                     final Region region,
                                                     final ScheduleEntity<?> schedule) {
        final InstanceSearchCriteria searchCriteria = new InstanceSearchCriteria();
        switch (schedule.getScheduleType()) {
            case SPECIFIED_RESOURCES, EXPIRATION -> searchCriteria.byInstanceIds(schedule.getResourceLocationInfos()
                    .stream()
                    .map(ScheduleResourceLocationInfo::getResourceId)
                    .collect(Collectors.toSet()));
            case MY_RESOURCES_IN_REGION -> searchCriteria.byOwner(schedule.getOwner());
            case MY_RESOURCES_WITH_TAG -> searchCriteria.byTags(Collections.singletonMap(
                    schedule.getTag().getKey(), schedule.getTag().getValue()));
            case RESOURCES_WITH_TAG -> searchCriteria.byOwner(schedule.getOwner())
                    .byTags(Collections.singletonMap(schedule.getTag().getKey(), schedule.getTag().getValue()));
            case null, default ->
                    throw new ServerException(String.format("Unknown schedule type: %s. Schedule: %s - %s",
                            schedule.getScheduleType(), schedule.getTenantName(), schedule.getScheduleName()));
        }
        return instanceService.find(tenant.getName(), searchCriteria).stream()
                .map(ScheduleInstance::new)
                .toList();
    }

    @Override
    public Collection<ScheduleInstance> acceptResourcesForScheduleExecution(final ScheduleEntity<?> schedule,
                                                                            final Collection<ScheduleInstance> resources) {
        final IScheduleAction scheduleAction = schedule.getNextAction();
        final Set<String> allowedStates = ALLOWED_INSTANCE_STATES_FOR_SCHEDULE_ACTION.get(scheduleAction);
        if (CollectionUtils.isEmpty(allowedStates)) {
            return resources;
        }

        return resources.stream()
                .filter(scheduleInstance -> acceptInstanceState(scheduleInstance, allowedStates, schedule))
                .toList();
    }

    private boolean acceptInstanceState(final ScheduleInstance scheduleInstance,
                                        final Set<String> allowedStates,
                                        final ScheduleEntity<?> schedule) {
        if (allowedStates.contains(scheduleInstance.getInstanceState())) {
            return true;
        }
        LOG.info("Schedule {} with action {} was not executed on instance {} due to state {}",
                schedule.getScheduleName(), schedule.getNextAction().getActionId(), scheduleInstance.getResourceId(),
                scheduleInstance.getInstanceState());
        return false;
    }

    @Override
    public IScheduleResourceType getResourceType() {
        return ScheduleResourceType.INSTANCE;
    }

    @Override
    public Collection<ScheduleResourceUpdateStatus> getResourceUpdateStatuses(final Tenant tenant,
                                                                              final Schedule schedule,
                                                                              final Set<String> resourceIds,
                                                                              final UpdateScheduleSpecifiedResourcesAction action) {
        final ScheduleResourceDescriptor resourceDescriptor = schedule.getResourceDescriptor();
        final Collection<ScheduleResourceLocationInfo> locationInfos = resourceDescriptor.getSelectionParamCasted();
        final Collection<ScheduleResourceUpdateStatus> statusesOverCurrentScheduleResources = action.analyze(
                resourceDescriptor.getResourceType(), resourceIds, locationInfos);
        final Set<String> analyzedResourceIds = statusesOverCurrentScheduleResources.stream()
                .map(ScheduleResourceUpdateStatus::getResourceLocationInfo)
                .map(ScheduleResourceLocationInfo::getResourceId)
                .collect(Collectors.toSet());
        final Set<String> resourceIdsToProcess = resourceIds.stream()
                .filter(id -> !analyzedResourceIds.contains(id))
                .collect(Collectors.toSet());
        final Map<String, Instance> instances = instanceService.find(tenant.getName(),
                        new InstanceSearchCriteria().byInstanceIds(resourceIdsToProcess))
                .stream().collect(Collectors.toMap(Instance::getInstanceId, Function.identity()));

        final Collection<ScheduleResourceUpdateStatus> result = new ArrayList<>(resourceIds.size());
        for (String resourceId : resourceIdsToProcess) {
            final Instance instance = instances.get(resourceId);
            if (instance == null) {
                result.add(ScheduleResourceUpdateStatus.failure(resourceDescriptor.getResourceType(),
                        new ScheduleResourceLocationInfo(resourceId, Collections.emptyMap()),
                        String.format("The instance with the ID %s is not found", resourceId)));
                continue;
            }
            if (ERROR_SCHEDULE_INSTANCE_STATES.contains(instance.getState())) {
                result.add(ScheduleResourceUpdateStatus.failure(resourceDescriptor.getResourceType(),
                        new ScheduleResourceLocationInfo(resourceId, Collections.emptyMap()),
                        String.format("Instances in the %s state", instance.getState())));
            } else {
                result.add(ScheduleResourceUpdateStatus.success(resourceDescriptor.getResourceType(),
                        new ScheduleResourceLocationInfo(resourceId, Collections.emptyMap())));
            }
        }
        result.addAll(statusesOverCurrentScheduleResources);
        return result;
    }

    @Override
    public void validateResourcesConfiguration(final Tenant tenant, final Schedule schedule) {
        final ScheduleResourceDescriptor resourceDescriptor = schedule.getResourceDescriptor();
        if (resourceDescriptor.getResourceSelectionType() != ScheduleResourceSelectionType.SPECIFIED) {
            return;
        }

        final Collection<ScheduleResourceLocationInfo> resourceLocationInfos = resourceDescriptor.getSelectionParamCasted();
        final Set<String> specifiedInstanceIds = resourceLocationInfos.stream()
                .map(ScheduleResourceLocationInfo::getResourceId)
                .collect(Collectors.toSet());
        final Collection<String> foundInstanceIds = instanceService.find(tenant.getName(),
                        new InstanceSearchCriteria().byInstanceIds(specifiedInstanceIds),
                        Collections.singleton(Instance.Fields.INSTANCE_ID))
                .stream()
                .map(Instance::getInstanceId)
                .toList();
        specifiedInstanceIds.stream()
                .filter(specifiedId -> !foundInstanceIds.contains(specifiedId))
                .findFirst()
                .ifPresent((notFoundInstanceId) -> {
                    throw new InvalidScheduleConfigurationException(
                            String.format("Invalid resource info. Instance %s not found", notFoundInstanceId));
                });
    }
}
