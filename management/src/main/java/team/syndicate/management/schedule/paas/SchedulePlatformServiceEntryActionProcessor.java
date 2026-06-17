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

import io.maestro3.schedule.engine.model.ScheduleEntity;
import io.maestro3.schedule.engine.resource.IScheduleResourceType;
import io.maestro3.schedule.engine.resource.ScheduleResourceDto;
import io.maestro3.schedule.engine.resource.processor.IScheduleResourceActionProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.schedule.ScheduleResourceType;
import team.syndicate.management.paas.IPlatformServiceManager;

@Component
public class SchedulePlatformServiceEntryActionProcessor implements IScheduleResourceActionProcessor<SchedulePlatformServiceEntry> {

    private final IPlatformServiceManager platformServiceManager;

    @Autowired
    public SchedulePlatformServiceEntryActionProcessor(IPlatformServiceManager platformServiceManager) {
        this.platformServiceManager = platformServiceManager;
    }


    @Override
    public void execute(final ScheduleResourceDto<SchedulePlatformServiceEntry> dto) {
        ScheduleEntity<?> schedule = dto.getSchedule();
        SchedulePlatformServiceEntry resource = dto.getResource();
        platformServiceManager.deactivateService(resource, schedule.getOwner());
    }

    @Override
    public IScheduleResourceType getSupportedType() {
        return ScheduleResourceType.PLATFORM_SERVICE;
    }
}
