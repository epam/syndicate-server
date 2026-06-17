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

package team.syndicate.management.schedule.paas;

import io.maestro3.schedule.engine.interfaces.IScheduleResourceService;
import io.maestro3.schedule.engine.model.ScheduleEntity;
import io.maestro3.schedule.engine.model.ScheduleType;
import io.maestro3.schedule.engine.model.resource.ScheduleResourceLocationInfo;
import io.maestro3.schedule.engine.resource.IScheduleResourceType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.paas.PlatformServiceEntry;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.schedule.ScheduleResourceType;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.management.service.IPlatformServiceEntryService;
import team.syndicate.utils.CollectionUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;

@Service
public class SchedulePlatformServiceEntryResourceService implements IScheduleResourceService<Tenant, Region, SchedulePlatformServiceEntry> {

    private final IPlatformServiceEntryService serviceEntryService;

    @Autowired
    public SchedulePlatformServiceEntryResourceService(IPlatformServiceEntryService serviceEntryService) {
        this.serviceEntryService = serviceEntryService;
    }


    @Override
    public Collection<SchedulePlatformServiceEntry> getResources(final Tenant tenant,
                                                                 final Region region,
                                                                 final ScheduleEntity<?> schedule) throws Exception {
        if (ScheduleType.EXPIRATION != schedule.getScheduleType()) {
            throw new IllegalStateException(String.format("Invalid schedule type: %s. Schedule: %s - %s",
                    schedule.getScheduleType(), schedule.getTenantName(), schedule.getScheduleName()));
        }

        final Set<ScheduleResourceLocationInfo> resourceLocationInfos = schedule.getResourceLocationInfos();
        if (CollectionUtils.isEmpty(resourceLocationInfos) || resourceLocationInfos.size() != 1) {
            throw new IllegalStateException(String.format("Malformed schedule: %s - %s",
                    schedule.getTenantName(), schedule.getScheduleName()));
        }
        final String serviceEntryId = resourceLocationInfos.iterator().next().getResourceId();
        final PlatformServiceEntry serviceEntry = serviceEntryService.findById(serviceEntryId)
                .orElseThrow(() -> new IllegalStateException("Service entry not found, ID: " + serviceEntryId));
        return Collections.singleton(new SchedulePlatformServiceEntry(serviceEntry));
    }

    @Override
    public Collection<SchedulePlatformServiceEntry> acceptResourcesForScheduleExecution(final ScheduleEntity<?> schedule,
                                                                                        final Collection<SchedulePlatformServiceEntry> resources) {
        return resources;
    }

    @Override
    public IScheduleResourceType getResourceType() {
        return ScheduleResourceType.PLATFORM_SERVICE;
    }
}
