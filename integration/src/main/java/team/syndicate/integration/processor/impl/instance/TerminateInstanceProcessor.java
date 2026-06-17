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

package team.syndicate.integration.processor.impl.instance;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.model.instance.SdkInstances;
import io.maestro3.sdk.v3.request.instance.TerminateInstanceRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Component;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.integration.processor.impl.AbstractChatRequestProcessor;
import team.syndicate.management.instance.IInstanceManagementService;

@Component
@Description("This function can delete virtual machine that already exists. You must alert user that this instance will " +
        "be removed permanently and ask for confirmation")
public class TerminateInstanceProcessor extends AbstractChatRequestProcessor<TerminateInstanceRequest, TerminateInstanceRequest, SdkInstances> {

    private final IInstanceManagementService instanceManagementService;

    @Autowired
    public TerminateInstanceProcessor(IInstanceManagementService instanceManagementService) {
        super(TerminateInstanceRequest.class);
        this.instanceManagementService = instanceManagementService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.TERMINATE_INSTANCE;
    }

    @Override
    protected SdkInstances processRequest(TerminateInstanceRequest request, RequestContext requestContext) {
        return instanceManagementService.terminateInstance(request);
    }
}
