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

package team.syndicate.integration.processor.impl.approval;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.core.ApprovalActionType;
import io.maestro3.sdk.v3.core.ApprovalResult;
import io.maestro3.sdk.v3.core.ResultStatus;
import io.maestro3.sdk.v3.request.approval.ExecuteApprovalActionRequest;
import io.maestro3.sdk.v3.request.instance.RunInstanceRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.instance.IInstanceManagementService;

import java.util.Map;
import java.util.Optional;

@Component
public class ExecuteApprovalActionProcessor extends AbstractApiRequestProcessor<ExecuteApprovalActionRequest, ApprovalResult> {

    private final IInstanceManagementService instanceManagementService;

    @Autowired
    public ExecuteApprovalActionProcessor(IInstanceManagementService instanceManagementService) {
        super(ExecuteApprovalActionRequest.class);
        this.instanceManagementService = instanceManagementService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.EXECUTE_APPROVAL_ACTION;
    }

    @Override
    protected ApprovalResult processRequest(ExecuteApprovalActionRequest request, RequestContext requestContext) {
        if (!"Run Instance".equals(request.getActionName())) {
            throw new BadRequestException(String.format("Approval type '%s' is not supported", request.getActionName()));
        }

        Map<String, String> params = request.getParams();
        Map<String, String> additionalParams = request.getAdditionalParams();
        String requester = requestContext.getRequester().email();
        RunInstanceRequest runInstanceRequest = RunInstanceRequest.builder()
                .withTenantName(additionalParams.get("tenantDisplayName"))
                .withRegion(params.get("Region"))
                .withOwner(requester)
                .withCount(Integer.parseInt(params.get("Count")))
                .withImageId(params.get("Image Alias"))
                .withInstanceName(params.get("Instance Name"))
                .withKeyName(params.get("Key Pair Name"))
                .withShape(params.get("Shape Alias"))
                .withStopAfter(Optional.ofNullable(params.get("Stop after")).map(Integer::valueOf).orElse(null))
                .withTerminateAfter(Optional.ofNullable(params.get("Terminate after")).map(Integer::valueOf).orElse(null))
                .build();
        instanceManagementService.runInstances(runInstanceRequest, requester);
        return ApprovalResult.builder()
                .withActionType(ApprovalActionType.APPROVE)
                .withMessage("Run instance was approved.")
                .withStatus(ResultStatus.SUCCESS)
                .build();
    }
}
