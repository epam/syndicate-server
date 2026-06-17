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
import io.maestro3.sdk.v3.model.schedule.SdkSchedule;
import io.maestro3.sdk.v3.request.schedule.DescribeSchedulesRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.schedule.params.DescribeScheduleParams;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.schedule.IScheduleManagementService;

import java.util.Comparator;
import java.util.List;

@Component
public class DescribeSchedulesProcessor extends AbstractApiRequestProcessor<DescribeSchedulesRequest, List<SdkSchedule>> {

    private final IScheduleManagementService scheduleManagementService;

    @Autowired
    public DescribeSchedulesProcessor(IScheduleManagementService scheduleManagementService) {
        super(DescribeSchedulesRequest.class);
        this.scheduleManagementService = scheduleManagementService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.DESCRIBE_SCHEDULES;
    }

    @Override
    protected List<SdkSchedule> processRequest(final DescribeSchedulesRequest request, final RequestContext requestContext) {
        BadRequestException.checkUnsupportedParam(request.getScheduleName(), "scheduleName");
        BadRequestException.checkUnsupportedParam(request.getScheduleGroup(), "scheduleGroup");
        BadRequestException.checkUnsupportedParam(request.getInstanceId(), "instanceId");
        BadRequestException.checkUnsupportedParam(request.getScheduleAction(), "scheduleAction");

        final DescribeScheduleParams params = new DescribeScheduleParams(request.getCloud().name(), request.getTenantName())
                .withRegionName(request.getRegion())
                .withScheduleTypeName(request.getScheduleType());
        return scheduleManagementService.listSchedules(params).stream()
                .map(Converter.Schedule::convertToSdk)
                .sorted(Comparator.comparing(SdkSchedule::getRegion)
                        .thenComparing(SdkSchedule::getScheduleName))
                .toList();
    }
}
