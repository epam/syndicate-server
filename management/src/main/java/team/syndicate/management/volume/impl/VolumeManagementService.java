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

package team.syndicate.management.volume.impl;

import io.maestro3.sdk.v3.client.IM3Client;
import io.maestro3.sdk.v3.core.M3Result;
import io.maestro3.sdk.v3.core.StaticPrincipal;
import io.maestro3.sdk.v3.model.instance.SdkVolume;
import io.maestro3.sdk.v3.request.IRegionRequest;
import io.maestro3.sdk.v3.request.volume.CreateAndAttachVolumeRequest;
import io.maestro3.sdk.v3.request.volume.DescribeVolumeRequest;
import io.maestro3.sdk.v3.request.volume.DetachVolumeRequest;
import io.maestro3.sdk.v3.request.volume.RemoveVolumeRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.region.Region;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.agent.response.AgentResponseHandler;
import team.syndicate.management.exception.api.ServerException;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.volume.IVolumeManagementService;

import java.util.List;
import java.util.function.BiFunction;

@Service
public class VolumeManagementService implements IVolumeManagementService {

    private final IRegionService regionService;
    private final ITenantService tenantService;
    private final IAgentClientFactory clientFactory;

    @Autowired
    public VolumeManagementService(IRegionService regionService,
                                   ITenantService tenantService,
                                   IAgentClientFactory clientFactory) {
        this.regionService = regionService;
        this.tenantService = tenantService;
        this.clientFactory = clientFactory;
    }

    @Override
    public List<SdkVolume> createAndAttachVolume(final CreateAndAttachVolumeRequest createAndAttachVolumeRequest) {
        return processVolumeAction(createAndAttachVolumeRequest, (request, client) ->
                client.resourceManager().createAndAttachVolume(StaticPrincipal.getPrincipal(), request));
    }

    @Override
    public List<SdkVolume> describeVolumes(final DescribeVolumeRequest describeVolumeRequest) {
        return processVolumeAction(describeVolumeRequest, (request, client) ->
                client.resourceManager().describeVolume(StaticPrincipal.getPrincipal(), describeVolumeRequest));
    }

    @Override
    public void detachVolume(final DetachVolumeRequest detachVolumeRequest) {
        processVolumeAction(detachVolumeRequest, (request, client) ->
                client.resourceManager().detachVolume(StaticPrincipal.getPrincipal(), request));
    }

    @Override
    public void deleteVolume(final RemoveVolumeRequest removeVolumeRequest) {
        processVolumeAction(removeVolumeRequest, (request, client) ->
                client.resourceManager().deleteVolume(StaticPrincipal.getPrincipal(), request));
    }

    private <R extends IRegionRequest, T> T processVolumeAction(final R request, final BiFunction<R, IM3Client, M3Result<T>> action) {
        final Region region = regionService.findByNameOrThrowException(request.getRegion());
        tenantService.findByDisplayNameAndRegionIdOrThrowException(
                request.getTenantName(), region.getCloud(), region.getRegionId());
        try {
            final IM3Client agentClient = clientFactory.syncClient(region);
            final M3Result<T> result = action.apply(request, agentClient);
            return AgentResponseHandler.handleAgentResponse(result);
        } catch (Exception e) {
            throw new ServerException("Failed to execute volume action. Reason: " + e.getMessage(), e);
        }
    }
}
