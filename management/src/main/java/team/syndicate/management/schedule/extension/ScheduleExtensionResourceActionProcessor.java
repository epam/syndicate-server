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

import io.maestro3.schedule.engine.resource.IScheduleResourceType;
import io.maestro3.schedule.engine.resource.ScheduleResourceDto;
import io.maestro3.schedule.engine.resource.processor.IScheduleResourceActionProcessor;
import io.maestro3.sdk.v3.core.M3Result;
import io.maestro3.sdk.v3.core.StaticPrincipal;
import io.maestro3.sdk.v3.request.ExecuteAdminCommandRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.extension.SyndicateExtension;
import team.syndicate.entity.db.schedule.ScheduleResourceType;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.agent.response.AgentResponseHandler;

import java.util.Map;

@Component
public class ScheduleExtensionResourceActionProcessor implements IScheduleResourceActionProcessor<ScheduleExtensionResource> {

    private final IAgentClientFactory clientFactory;

    @Autowired
    public ScheduleExtensionResourceActionProcessor(IAgentClientFactory clientFactory) {
        this.clientFactory = clientFactory;
    }

    @Override
    public void execute(final ScheduleResourceDto<ScheduleExtensionResource> dto) {
        final ScheduleExtensionResource scheduleExtensionResource = dto.getResource();
        final SyndicateExtension extension = scheduleExtensionResource.extension();
        final ExecuteAdminCommandRequest request = ExecuteAdminCommandRequest.builder()
                .withType("EXECUTE_SCHEDULE_ACTION")
                .withParams(Map.of(
                        "scheduleName", dto.getSchedule().getScheduleName(),
                        "action", dto.getSchedule().getNextAction().getActionId(),
                        "resourceType", scheduleExtensionResource.resourceType(),
                        "resourceId", scheduleExtensionResource.getResourceId()
                ))
                .build();
        final M3Result<Map<String, Object>> result = clientFactory.syncClient(extension)
                .adminManager()
                .executeCommand(StaticPrincipal.getPrincipal(), request);
        AgentResponseHandler.handleAgentResponse(result);
    }

    @Override
    public IScheduleResourceType getSupportedType() {
        return ScheduleResourceType.EXTENSION_RESOURCE;
    }
}
