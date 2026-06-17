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

package team.syndicate.management.schedule.extension;

import io.maestro3.schedule.engine.interfaces.IScheduleResourceService;
import io.maestro3.schedule.engine.model.ScheduleEntity;
import io.maestro3.schedule.engine.resource.IScheduleResourceType;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.extension.SyndicateExtension;
import team.syndicate.entity.db.schedule.ScheduleResourceType;

import java.util.Collection;

@Service
public class ScheduleExtensionResourceService implements IScheduleResourceService<SyndicateExtension, SyndicateExtension, ScheduleExtensionResource> {
    @Override
    public Collection<ScheduleExtensionResource> getResources(final SyndicateExtension tenant,
                                                              final SyndicateExtension region,
                                                              final ScheduleEntity<?> schedule) throws Exception {
        return schedule.getResourceLocationInfos().stream()
                .map(info -> new ScheduleExtensionResource(tenant,
                        info.getResourceLocationInfoMap().get("resourceType"), info.getResourceId()))
                .toList();
    }

    @Override
    public Collection<ScheduleExtensionResource> acceptResourcesForScheduleExecution(final ScheduleEntity<?> schedule,
                                                                                     final Collection<ScheduleExtensionResource> resources) {
        return resources;
    }

    @Override
    public IScheduleResourceType getResourceType() {
        return ScheduleResourceType.EXTENSION_RESOURCE;
    }
}
