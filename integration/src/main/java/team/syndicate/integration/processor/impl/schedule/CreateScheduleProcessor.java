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

package team.syndicate.integration.processor.impl.schedule;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.model.instance.SdkResourceTag;
import io.maestro3.sdk.v3.model.schedule.SdkSchedule;
import io.maestro3.sdk.v3.request.schedule.CreateScheduleRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.schedule.Schedule;
import team.syndicate.entity.schedule.params.CreateScheduleParams;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.schedule.IScheduleManagementService;
import team.syndicate.utils.StringUtils;

import java.util.stream.Collectors;

@Component
public class CreateScheduleProcessor extends AbstractApiRequestProcessor<CreateScheduleRequest, SdkSchedule> {

    private final IScheduleManagementService managementService;

    @Autowired
    public CreateScheduleProcessor(IScheduleManagementService managementService) {
        super(CreateScheduleRequest.class);
        this.managementService = managementService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.CREATE_SCHEDULE;
    }

    @Override
    protected SdkSchedule processRequest(final CreateScheduleRequest request, final RequestContext requestContext) {
        final CreateScheduleParams params = gatherParams(request, requestContext);
        final Schedule schedule = managementService.createSchedule(params);
        return Converter.Schedule.convertToSdk(schedule);
    }

    private CreateScheduleParams gatherParams(final CreateScheduleRequest request, final RequestContext requestContext) {
        final SdkSchedule schedule = request.getSchedule();
        return new CreateScheduleParams()
                .withTenantDisplayName(schedule.getTenantName())
                .withRegionName(schedule.getRegion())
                .withCloud(schedule.getCloud().name())
                .withName(schedule.getDisplayName())
                .withCron(schedule.getCron())
                .withSecondCron(schedule.getSecondCrone())
                .withDescription(schedule.getDescription())
                .withAction(schedule.getAction())
                .withType(schedule.getScheduleType())
                .withOwner(requestContext.getRequester().email())
                .withTag(getTag(schedule))
                .withInstances(schedule.getInstances().stream()
                        .map(map -> map.get("instanceId"))
                        .map(String.class::cast)
                        .filter(StringUtils::isNotBlank)
                        .collect(Collectors.toSet()))
                .withServiceEntryId(schedule.getServiceEntryId())
                .withPeriodical(schedule.isPeriodical())
                .withOverwrite(request.isOverwrite())
                .withPublicCreation(true);
    }

    private CreateScheduleParams.ScheduleResourceTag getTag(final SdkSchedule schedule) {
        final SdkResourceTag tag = schedule.getTag();
        if (tag == null) {
            return null;
        }
        return new CreateScheduleParams.ScheduleResourceTag()
                .withKey(tag.getKey())
                .withValue(tag.getValue());
    }
}
