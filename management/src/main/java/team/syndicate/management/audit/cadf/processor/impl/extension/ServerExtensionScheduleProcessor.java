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

package team.syndicate.management.audit.cadf.processor.impl.extension;

import io.maestro3.cadf.converter.ICadfConverter;
import io.maestro3.cadf.model.CadfAuditEvent;
import io.maestro3.cadf.model.CadfResourceTypes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.cadf.extension.CadfExtensionScheduleData;
import team.syndicate.entity.schedule.ExtensionScheduleResourceInfo;
import team.syndicate.entity.schedule.params.CreateScheduleParams;
import team.syndicate.entity.schedule.params.DeleteScheduleParams;
import team.syndicate.management.audit.cadf.processor.ICadfEventProcessor;
import team.syndicate.management.schedule.IScheduleManagementService;

@Component
public class ServerExtensionScheduleProcessor implements ICadfEventProcessor {

    private static final Logger LOG = LoggerFactory.getLogger(ServerExtensionScheduleProcessor.class);

    private final IScheduleManagementService scheduleManagementService;
    private final ICadfConverter<CadfExtensionScheduleData> cadfConverter;

    @Autowired
    public ServerExtensionScheduleProcessor(IScheduleManagementService scheduleManagementService,
                                            ICadfConverter<CadfExtensionScheduleData> cadfConverter) {
        this.scheduleManagementService = scheduleManagementService;
        this.cadfConverter = cadfConverter;
    }

    @Override
    public String getEventGroup() {
        return CadfResourceTypes.privateAgent().getRelativeUri();
    }

    @Override
    public String getTargetType() {
        return "server_extension_schedule";
    }

    @Override
    public void processEvent(CadfAuditEvent cadfEvent) {
        final CadfExtensionScheduleData scheduleData = cadfConverter.unconvert(cadfEvent);
        final String action = cadfEvent.getAction();
        switch (action) {
            case "create" -> createSchedule(scheduleData);
            case "update" -> updateSchedule(scheduleData);
            case "delete" -> deleteSchedule(scheduleData);
            case null, default -> LOG.error("Unsupported extension schedule action: {}", action);
        }
    }

    private void createSchedule(final CadfExtensionScheduleData scheduleData) {
        final CreateScheduleParams params = getCreateScheduleParams(scheduleData);
        scheduleManagementService.createSchedule(params);
        LOG.debug("Created new extension schedule: {}, extension: {}", scheduleData.getScheduleName(), scheduleData.getExtensionId());
    }

    private void updateSchedule(final CadfExtensionScheduleData scheduleData) {
        final CreateScheduleParams params = getCreateScheduleParams(scheduleData)
                .withOverwrite(true);
        scheduleManagementService.createSchedule(params);
        LOG.debug("Updated extension schedule: {}, extension: {}", scheduleData.getScheduleName(), scheduleData.getExtensionId());
    }

    private static CreateScheduleParams getCreateScheduleParams(CadfExtensionScheduleData scheduleData) {
        return new CreateScheduleParams()
                .withExtensionId(scheduleData.getExtensionId())
                .withName(scheduleData.getScheduleName())
                .withCron(scheduleData.getCron())
                .withSecondCron(scheduleData.getSecondCron())
                .withNextRun(scheduleData.getNextRun())
                .withDescription(scheduleData.getDescription())
                .withAction(scheduleData.getAction())
                .withSecondAction(scheduleData.getSecondAction())
                .withType(scheduleData.getType())
                .withOwner(scheduleData.getOwner())
                .withExtensionScheduleResourceInfo(
                        new ExtensionScheduleResourceInfo(scheduleData.getResourceType(), scheduleData.getResourceId()))
                .withPeriodical(scheduleData.isPeriodical());
    }

    private void deleteSchedule(final CadfExtensionScheduleData scheduleData) {
        final DeleteScheduleParams params = new DeleteScheduleParams(
                scheduleData.getExtensionId(), scheduleData.getScheduleName());
        scheduleManagementService.deleteSchedule(params);
        LOG.debug("Deleted extension schedule: {}, extension: {}", scheduleData.getScheduleName(), scheduleData.getExtensionId());
    }
}
