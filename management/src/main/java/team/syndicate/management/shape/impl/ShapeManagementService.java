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

package team.syndicate.management.shape.impl;

import io.maestro3.sdk.v3.client.IM3Client;
import io.maestro3.sdk.v3.core.M3Result;
import io.maestro3.sdk.v3.core.StaticPrincipal;
import io.maestro3.sdk.v3.model.SdkCloud;
import io.maestro3.sdk.v3.model.agent.SdkPrivateAgentShapeInfo;
import io.maestro3.sdk.v3.model.shape.SdkShapeInfo;
import io.maestro3.sdk.v3.request.agent.ListNativeShapesRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.agent.PrivateAgentInfo;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.agent.response.AgentResponseHandler;
import team.syndicate.management.exception.api.ServerException;
import team.syndicate.management.service.IPrivateAgentService;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.shape.IShapeManagementService;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.SizeUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ShapeManagementService implements IShapeManagementService {

    private final IRegionService regionService;
    private final ITenantService tenantService;
    private final IPrivateAgentService privateAgentService;
    private final IAgentClientFactory agentClientFactory;

    @Autowired
    public ShapeManagementService(IRegionService regionService,
                                  ITenantService tenantService,
                                  IPrivateAgentService privateAgentService,
                                  IAgentClientFactory agentClientFactory) {
        this.regionService = regionService;
        this.tenantService = tenantService;
        this.privateAgentService = privateAgentService;
        this.agentClientFactory = agentClientFactory;
    }

    @Override
    public Collection<SdkShapeInfo> listShapes(final String cloud, final String regionName, final String tenantDisplayName) {
        final Region region = regionService.findByNameOrThrowException(regionName);
        final Tenant tenant = tenantService.findByDisplayNameAndRegionIdOrThrowException(
                tenantDisplayName, cloud, region.getRegionId());
        final Map<String, String> shapeMapping = region.getShapeMapping();
        if (CollectionUtils.isEmpty(shapeMapping)) {
            throw new ServerException(String.format("Shape mapping not configured for region %s", region.getName()));
        }

        final Map<String, SdkPrivateAgentShapeInfo> agentShapeInfos = getAgentShapeInfoMap(region, tenant);
        final Collection<SdkShapeInfo> sdkShapeInfos = new ArrayList<>();
        for (final Map.Entry<String, String> shapeMappingEntry : shapeMapping.entrySet()) {
            final String serverShapeName = shapeMappingEntry.getKey();
            final String agentShapeAlias = shapeMappingEntry.getValue();
            final SdkPrivateAgentShapeInfo agentShapeInfo = agentShapeInfos.get(agentShapeAlias);
            if (agentShapeInfo == null) {
                continue;
            }

            final SdkShapeInfo sdkShapeInfo = buildSdkShapeInfo(serverShapeName, agentShapeInfo);
            sdkShapeInfos.add(sdkShapeInfo);
        }
        return sdkShapeInfos;
    }

    private Map<String, SdkPrivateAgentShapeInfo> getAgentShapeInfoMap(Region region, Tenant tenant) {
        final PrivateAgentInfo privateAgentInfo = privateAgentService.find(tenant, region)
                .orElseThrow(() -> new ServerException(String.format("Private agent for %s tenant's region %s not found",
                        tenant.getDisplayName(), region.getName())));
        final IM3Client agentClient = agentClientFactory.syncClient(privateAgentInfo);
        final ListNativeShapesRequest request = ListNativeShapesRequest.builder()
                .withCloud(SdkCloud.fromValue(tenant.getCloud()))
                .withNativeRegion(region.getNativeName())
                .withTenantName(tenant.getDisplayName())
                .withPrivateAgentName(privateAgentInfo.getName())
                .build();
        final M3Result<List<SdkPrivateAgentShapeInfo>> result = agentClient.privateAgentManager()
                .listNativeShapes(StaticPrincipal.getPrincipal(), request);
        return AgentResponseHandler.handleAgentResponse(result).stream()
                .collect(Collectors.toMap(SdkPrivateAgentShapeInfo::getName, Function.identity()));
    }

    private SdkShapeInfo buildSdkShapeInfo(final String serverShapeName, final SdkPrivateAgentShapeInfo agentShapeInfo) {
        final SdkShapeInfo sdkShapeInfo = new SdkShapeInfo();
        sdkShapeInfo.setName("Private agent");
        sdkShapeInfo.setShape(serverShapeName);
        sdkShapeInfo.setCpuCount(agentShapeInfo.getCpu());
        sdkShapeInfo.setMemory(SizeUtils.convertMbToGb(agentShapeInfo.getMemoryMb()));
        sdkShapeInfo.setStorageGb(SizeUtils.convertMbToGb(Math.toIntExact(agentShapeInfo.getDiskSizeMb())));
        sdkShapeInfo.setNativeInstanceType(agentShapeInfo.getName());
        return sdkShapeInfo;
    }
}
