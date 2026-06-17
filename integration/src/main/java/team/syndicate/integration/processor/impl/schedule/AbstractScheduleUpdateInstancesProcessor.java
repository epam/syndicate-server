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

import io.maestro3.sdk.v3.request.instance.ScheduleInstancesRequest;
import team.syndicate.entity.db.schedule.ScheduleResourceType;
import team.syndicate.entity.schedule.ScheduleResourceUpdateStatus;
import team.syndicate.entity.schedule.UpdateScheduleSpecifiedResourcesAction;
import team.syndicate.entity.schedule.params.UpdateScheduleSpecifiedResourcesParams;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.schedule.IScheduleManagementService;

import java.util.Collection;
import java.util.List;

public abstract class AbstractScheduleUpdateInstancesProcessor<R extends ScheduleInstancesRequest>
        extends AbstractApiRequestProcessor<R, List<AbstractScheduleUpdateInstancesProcessor.ScheduleInstancesStatus>> {

    private final IScheduleManagementService scheduleManagementService;

    protected AbstractScheduleUpdateInstancesProcessor(Class<R> requestClass,
                                                       IScheduleManagementService scheduleManagementService) {
        super(requestClass);
        this.scheduleManagementService = scheduleManagementService;
    }

    @Override
    protected List<ScheduleInstancesStatus> processRequest(R request, RequestContext requestContext) {
        final UpdateScheduleSpecifiedResourcesParams params = new UpdateScheduleSpecifiedResourcesParams()
                .withCloud(request.getCloud().name())
                .withTenantDisplayName(request.getTenantName())
                .withRegionName(request.getRegion())
                .withScheduleName(request.getScheduleName())
                .withResourceType(ScheduleResourceType.INSTANCE)
                .withResourceIds(request.getInstanceIds())
                .withAction(getAction());
        final Collection<ScheduleResourceUpdateStatus> scheduleResourceUpdateStatuses = scheduleManagementService.updateSpecifiedResources(params);
        return scheduleResourceUpdateStatuses.stream()
                .map(this::convert)
                .toList();
    }

    protected abstract UpdateScheduleSpecifiedResourcesAction getAction();

    private ScheduleInstancesStatus convert(final ScheduleResourceUpdateStatus status) {
        return new ScheduleInstancesStatus(status.getResourceLocationInfo().getResourceId(), status.isSuccess(), status.getMessage());
    }

    public record ScheduleInstancesStatus(String instanceId, boolean success, String reason) {}
}
