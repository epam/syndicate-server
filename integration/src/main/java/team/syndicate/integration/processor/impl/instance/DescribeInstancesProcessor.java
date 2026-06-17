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

import io.maestro3.sdk.v3.client.IM3Client;
import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.core.M3Result;
import io.maestro3.sdk.v3.core.StaticPrincipal;
import io.maestro3.sdk.v3.model.instance.SdkInstance;
import io.maestro3.sdk.v3.model.instance.SdkInstances;
import io.maestro3.sdk.v3.request.instance.DescribeInstanceRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractChatRequestProcessor;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.agent.response.AgentResponseHandler;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ITenantService;
import team.syndicate.utils.CollectionUtils;

import java.util.List;
import java.util.Set;

@Component
@Description("This function retrieves information about the user's virtual machines. " +
        "Function response includes information about the ID, state, ip and other " +
        "configuration of the virtual machine. The user must specify the tenant name and region name")
public class DescribeInstancesProcessor extends AbstractChatRequestProcessor<DescribeInstanceRequest, DescribeInstanceRequest, SdkInstances> {

    private final IAgentClientFactory clientFactory;

    @Autowired
    public DescribeInstancesProcessor(IRegionService regionService, ITenantService tenantService,
                                      IAgentClientFactory clientFactory) {
        super(DescribeInstanceRequest.class);
        this.regionService = regionService;
        this.tenantService = tenantService;
        this.clientFactory = clientFactory;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.DESCRIBE_INSTANCE;
    }

    @Override
    protected SdkInstances processRequest(DescribeInstanceRequest request, RequestContext requestContext) {
        validateRequest(request);

        String regionName = request.getRegion();
        String tenantName = request.getTenantName();
        Region region = requestContext.getRegion(regionName);
        Tenant tenant = requestContext.getTenant(tenantName, region);
        DescribeInstanceRequest agentRequest = DescribeInstanceRequest.builder()
                .withRegion(region.getName())
                .withTenantName(tenant.getDisplayName())
                .withInstanceIds(request.getInstanceIds())
                .build();
        IM3Client agentClient = clientFactory.syncClient(region);
        M3Result<SdkInstances> result = agentClient.resourceManager().describeInstance(StaticPrincipal.getPrincipal(), agentRequest);
        SdkInstances sdkInstances = AgentResponseHandler.handleAgentResponse(result);
        return filterAgentResponse(sdkInstances, request);
    }

    private SdkInstances filterAgentResponse(SdkInstances response, DescribeInstanceRequest request) {
        List<SdkInstance> sdkInstances = response.getSdkInstances();
        Set<String> instanceIds = request.getInstanceIds();
        if (CollectionUtils.isEmpty(instanceIds) || CollectionUtils.isEmpty(sdkInstances)) {
            return response;
        }

        List<SdkInstance> filteredInstances = sdkInstances.stream()
                .filter(sdkInstance -> instanceIds.contains(sdkInstance.getInstanceId()))
                .toList();
        return new SdkInstances(filteredInstances);
    }

    private void validateRequest(DescribeInstanceRequest request) {
        BadRequestException.checkUnsupportedParam(request.getResourceTag(), "resourceTag");
        BadRequestException.checkUnsupportedParam(request.isAll(), "all");
        BadRequestException.checkUnsupportedParam(request.getInstanceStates(), "instanceStates");
        BadRequestException.checkUnsupportedParam(request.getResourceGroup(), "resourceGroup");
        BadRequestException.checkUnsupportedParam(request.getAvailabilityZone(), "availabilityZone");
        BadRequestException.checkUnsupportedParam(request.isInsights(), "insights");
        BadRequestException.checkUnsupportedParam(request.getSource(), "source");
        BadRequestException.checkUnsupportedParam(request.getGroup(), "group");
        BadRequestException.checkUnsupportedParam(request.getRiskFactor(), "riskFactor");
        BadRequestException.checkUnsupportedParam(request.isSchedules(), "schedules");
        BadRequestException.checkUnsupportedParam(request.getOwner(), "owner");
    }
}
