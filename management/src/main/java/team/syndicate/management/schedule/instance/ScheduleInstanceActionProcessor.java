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
import io.maestro3.schedule.engine.resource.IScheduleResourceType;
import io.maestro3.schedule.engine.resource.ScheduleResourceDto;
import io.maestro3.schedule.engine.resource.processor.IScheduleResourceActionProcessor;
import io.maestro3.sdk.v3.request.instance.StartInstanceRequest;
import io.maestro3.sdk.v3.request.instance.StopInstanceRequest;
import io.maestro3.sdk.v3.request.instance.TerminateInstanceRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.schedule.ScheduleAction;
import team.syndicate.entity.db.schedule.ScheduleResourceType;
import team.syndicate.management.instance.IInstanceManagementService;

@Component
public class ScheduleInstanceActionProcessor implements IScheduleResourceActionProcessor<ScheduleInstance> {

    private static final Logger LOG = LoggerFactory.getLogger(ScheduleInstanceActionProcessor.class);

    private final IInstanceManagementService managementService;

    @Autowired
    public ScheduleInstanceActionProcessor(IInstanceManagementService managementService) {
        this.managementService = managementService;
    }

    @Override
    public void execute(final ScheduleResourceDto<ScheduleInstance> dto) {
        final ScheduleEntity<?> schedule = dto.getSchedule();
        final ScheduleAction action = (ScheduleAction) schedule.getNextAction();

        switch (action) {
            case START: {
                StartInstanceRequest request = StartInstanceRequest.builder()
                        .withTenantName(dto.getResource().instance().getTenantDisplayName())
                        .withRegion(dto.getResource().getRegionName())
                        .withInstanceId(dto.getResource().getResourceId())
                        .build();
                managementService.startInstance(request);
                break;
            }
            case STOP: {
                StopInstanceRequest request = StopInstanceRequest.builder()
                        .withTenantName(dto.getResource().instance().getTenantDisplayName())
                        .withRegion(dto.getResource().getRegionName())
                        .withInstanceId(dto.getResource().getResourceId())
                        .build();
                managementService.stopInstance(request);
                break;
            }
            case DESTROY: {
                TerminateInstanceRequest request = TerminateInstanceRequest.builder()
                        .withTenantName(dto.getResource().instance().getTenantDisplayName())
                        .withRegion(dto.getResource().getRegionName())
                        .withInstanceId(dto.getResource().getResourceId())
                        .build();
                managementService.terminateInstance(request);
                break;
            }
            case null, default:
                LOG.error("Unknown schedule action: {}. Schedule: {} - {}",
                        action, schedule.getTenantName(), schedule.getScheduleName());
        }

    }

    @Override
    public IScheduleResourceType getSupportedType() {
        return ScheduleResourceType.INSTANCE;
    }
}
