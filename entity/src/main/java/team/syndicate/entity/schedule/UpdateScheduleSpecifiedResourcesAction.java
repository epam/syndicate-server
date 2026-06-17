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
import team.syndicate.entity.db.schedule.ScheduleResourceDescriptor;
import team.syndicate.entity.db.schedule.ScheduleResourceType;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum UpdateScheduleSpecifiedResourcesAction {

    ADD {
        @Override
        public Collection<ScheduleResourceUpdateStatus> analyze(final ScheduleResourceType resourceType,
                                                                final Set<String> resourceIds,
                                                                final Collection<ScheduleResourceLocationInfo> scheduleResources) {
            return scheduleResources.stream()
                    .filter(scheduleResource -> resourceIds.contains(scheduleResource.getResourceId()))
                    .map(scheduleResource -> ScheduleResourceUpdateStatus.failure(resourceType, scheduleResource,
                            "The resource is already added to this schedule"))
                    .toList();
        }

        @Override
        Collection<ScheduleResourceLocationInfo> updateLocationInfos(final Collection<ScheduleResourceLocationInfo> currentInfos,
                                                                     final Collection<ScheduleResourceLocationInfo> successInfos) {
            return Stream.of(currentInfos, successInfos)
                    .flatMap(Collection::stream)
                    .toList();
        }
    },
    REMOVE {
        @Override
        public Collection<ScheduleResourceUpdateStatus> analyze(final ScheduleResourceType resourceType,
                                                                final Set<String> resourceIds,
                                                                final Collection<ScheduleResourceLocationInfo> scheduleResources) {
            final Collection<String> scheduleResourceIds = scheduleResources.stream()
                    .map(ScheduleResourceLocationInfo::getResourceId)
                    .collect(Collectors.toSet());
            return resourceIds.stream()
                    .filter(resourceId -> !scheduleResourceIds.contains(resourceId))
                    .map(resourceId -> new ScheduleResourceLocationInfo(resourceId, Collections.emptyMap()))
                    .map(info -> ScheduleResourceUpdateStatus.failure(resourceType, info,
                            "The resource is not found in this schedule"))
                    .toList();
        }

        @Override
        Collection<ScheduleResourceLocationInfo> updateLocationInfos(final Collection<ScheduleResourceLocationInfo> currentInfos,
                                                                     final Collection<ScheduleResourceLocationInfo> successInfos) {
            final Collection<String> resourceIdsToRemove = successInfos.stream()
                    .map(ScheduleResourceLocationInfo::getResourceId)
                    .collect(Collectors.toSet());
            return currentInfos.stream()
                    .filter(info -> !resourceIdsToRemove.contains(info.getResourceId()))
                    .toList();
        }
    };

    public abstract Collection<ScheduleResourceUpdateStatus> analyze(ScheduleResourceType resourceType, Set<String> resourceIds,
                                                                     Collection<ScheduleResourceLocationInfo> scheduleResources);

    public ScheduleResourceDescriptor updateResourceDescriptor(final ScheduleResourceDescriptor currentDescriptor,
                                                               final Collection<ScheduleResourceLocationInfo> successInfos) {
        final Collection<ScheduleResourceLocationInfo> resourceLocationInfos = currentDescriptor.getSelectionParamCasted();
        final Collection<ScheduleResourceLocationInfo> newInfos = updateLocationInfos(resourceLocationInfos, successInfos);
        return ScheduleResourceDescriptor.specified(currentDescriptor.getResourceType(), newInfos);
    }

    abstract Collection<ScheduleResourceLocationInfo> updateLocationInfos(Collection<ScheduleResourceLocationInfo> currentInfos,
                                                                          Collection<ScheduleResourceLocationInfo> successInfos);
}
