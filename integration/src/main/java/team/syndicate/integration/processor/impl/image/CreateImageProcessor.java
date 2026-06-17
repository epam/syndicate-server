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

package team.syndicate.integration.processor.impl.image;

import io.maestro3.sdk.v3.client.IM3Client;
import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.core.M3Result;
import io.maestro3.sdk.v3.core.StaticPrincipal;
import io.maestro3.sdk.v3.model.image.SdkImage;
import io.maestro3.sdk.v3.request.image.CreateImageRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.agent.response.AgentResponseHandler;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ITenantService;

import java.util.List;

@Component
public class CreateImageProcessor extends AbstractApiRequestProcessor<CreateImageRequest, List<SdkImage>> {

    private final IAgentClientFactory agentClientFactory;

    @Autowired
    public CreateImageProcessor(IRegionService regionService,
                                ITenantService tenantService,
                                IAgentClientFactory agentClientFactory) {
        super(CreateImageRequest.class);
        this.regionService = regionService;
        this.tenantService = tenantService;
        this.agentClientFactory = agentClientFactory;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.CREATE_IMAGE;
    }

    @Override
    protected List<SdkImage> processRequest(CreateImageRequest request, RequestContext requestContext) {
        String regionName = request.getRegion();
        String tenantDisplayName = request.getTenantName();
        Region region = requestContext.getRegion(regionName);
        Tenant tenant = requestContext.getTenant(tenantDisplayName, region);
        CreateImageRequest agentRequest = CreateImageRequest.builder()
                .withTenantName(tenant.getDisplayName())
                .withRegion(region.getName())
                .withInstanceId(request.getInstanceId())
                .withName(request.getName())
                .withDescription(request.getDescription())
                .withOwner(requestContext.getRequester().email())
                .build();
        IM3Client agentClient = agentClientFactory.syncClient(region);
        M3Result<List<SdkImage>> result = agentClient.resourceManager().createImage(StaticPrincipal.getPrincipal(), agentRequest);
        return AgentResponseHandler.handleAgentResponse(result); // todo move to image management service
    }
}
