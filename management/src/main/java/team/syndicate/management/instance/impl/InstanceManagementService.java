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

package team.syndicate.management.instance.impl;

import io.maestro3.chef.client.context.IChefContext;
import io.maestro3.chef.client.context.IChefContextFactory;
import io.maestro3.chef.model.ChefRoleInfo;
import io.maestro3.chef.model.script.InitScript;
import io.maestro3.chef.provider.IInitScriptsProvider;
import io.maestro3.chef.service.IAutoconfigurationFacade;
import io.maestro3.chef.service.IChefInfoService;
import io.maestro3.schedule.engine.model.ScheduleType;
import io.maestro3.sdk.v3.client.IM3Client;
import io.maestro3.sdk.v3.core.M3Result;
import io.maestro3.sdk.v3.core.StaticPrincipal;
import io.maestro3.sdk.v3.model.SdkCloud;
import io.maestro3.sdk.v3.model.instance.SdkInstance;
import io.maestro3.sdk.v3.model.instance.SdkInstances;
import io.maestro3.sdk.v3.model.instance.SdkResourceTag;
import io.maestro3.sdk.v3.model.instance.SdkResourceTagDto;
import io.maestro3.sdk.v3.request.instance.InstanceActionRequest;
import io.maestro3.sdk.v3.request.instance.RebootInstanceRequest;
import io.maestro3.sdk.v3.request.instance.RunInstanceRequest;
import io.maestro3.sdk.v3.request.instance.StartInstanceRequest;
import io.maestro3.sdk.v3.request.instance.StopInstanceRequest;
import io.maestro3.sdk.v3.request.instance.TerminateInstanceRequest;
import io.maestro3.sdk.v3.request.tag.UpdateTagsRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.image.Image;
import team.syndicate.entity.db.image.OsType;
import team.syndicate.entity.db.instance.Instance;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.schedule.ScheduleAction;
import team.syndicate.entity.db.ssh_key.SshKey;
import team.syndicate.entity.db.ssh_key.SshKeySpread;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.schedule.params.CreateScheduleParams;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.agent.response.AgentResponseHandler;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.exception.api.ServerException;
import team.syndicate.management.instance.IInstanceManagementService;
import team.syndicate.management.schedule.IScheduleManagementService;
import team.syndicate.management.service.IImageService;
import team.syndicate.management.service.IInstanceService;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ISshKeyService;
import team.syndicate.management.service.ITenantService;
import team.syndicate.utils.Asserts;
import team.syndicate.utils.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

@Service
public class InstanceManagementService implements IInstanceManagementService {

    private static final Logger LOG = LoggerFactory.getLogger(InstanceManagementService.class);

    private final IRegionService regionService;
    private final ITenantService tenantService;
    private final IImageService imageService;
    private final ISshKeyService sshKeyService;
    private final IInstanceService instanceService;
    private final IAgentClientFactory clientFactory;
    private final IScheduleManagementService scheduleManagementService;
    private final IChefInfoService chefInfoService;
    private final IAutoconfigurationFacade autoconfigurationFacade;
    private final IChefContextFactory chefContextFactory;
    private final IInitScriptsProvider initScriptsProvider;

    @Autowired
    public InstanceManagementService(IRegionService regionService,
                                     ITenantService tenantService,
                                     IImageService imageService,
                                     ISshKeyService sshKeyService,
                                     IInstanceService instanceService,
                                     IAgentClientFactory clientFactory,
                                     IScheduleManagementService scheduleManagementService, IChefInfoService chefInfoService, IAutoconfigurationFacade autoconfigurationFacade, IChefContextFactory chefContextFactory, IInitScriptsProvider initScriptsProvider) {
        this.regionService = regionService;
        this.tenantService = tenantService;
        this.imageService = imageService;
        this.sshKeyService = sshKeyService;
        this.instanceService = instanceService;
        this.clientFactory = clientFactory;
        this.scheduleManagementService = scheduleManagementService;
        this.chefInfoService = chefInfoService;
        this.autoconfigurationFacade = autoconfigurationFacade;
        this.chefContextFactory = chefContextFactory;
        this.initScriptsProvider = initScriptsProvider;
    }

    @Override
    public SdkInstances runInstances(RunInstanceRequest request, String requester) {
        validateRequest(request);
        Region region = regionService.findByNameOrThrowException(request.getRegion());
        Tenant tenant = tenantService.findByDisplayNameAndRegionIdOrThrowException(
                request.getTenantName(), region.getCloud(), region.getRegionId());
        String owner = resolveOwner(request, requester);
        SshKey key = getKey(request.getKeyName(), owner, tenant, region);
        Image image = imageService.findByImageId(region.getRegionId(), tenant.getName(), request.getImageId())
                .orElseThrow(() -> new BadRequestException(String.format("Image %s not found", request.getImageId())));
        String shape = determineShape(region, tenant, request.getShape());
        SdkInstances sdkInstances = transferRunToAgent(region, tenant, image, key, shape, request, owner);
        Map<String, Map<String, String>> instanceTags = sdkInstances.getSdkInstances().stream()
                .collect(Collectors.toMap(SdkInstance::getInstanceId, sdkInstance -> setInstanceTags(tenant, region, sdkInstance, request.getInstanceName())));
        List<Instance> instances = sdkInstances.getSdkInstances().stream()
                .map(sdkInstance -> Converter.Instance.convert(sdkInstance, region, tenant, instanceTags.get(sdkInstance.getInstanceId())))
                .toList();
        instanceService.save(instances);
        scheduleInstancesExpiration(instances, request);
        return sdkInstances;
    }

    private void validateRequest(final RunInstanceRequest request) {
        final Integer stopAfter = request.getStopAfter();
        final Integer terminateAfter = request.getTerminateAfter();
        if (stopAfter != null) {
            Asserts.isPositive(stopAfter, "stopAfter");
        }
        if (terminateAfter != null) {
            Asserts.isPositive(terminateAfter, "terminateAfter");
        }
        if (stopAfter != null && terminateAfter != null && terminateAfter <= stopAfter) {
            throw new BadRequestException("Instances cannot be stopped after or during their termination. Stop time must be less than expiration time");
        }
    }

    private SshKey getKey(String keyName, String owner, Tenant tenant, Region region) {
        BadRequestException.checkNotBlank(keyName, "keyName");
        SshKey sshKey = sshKeyService.findByOwnerAndNameOrThrowException(owner, keyName);
        final boolean isKeyAvailable = Optional.ofNullable(sshKey.getSpreads())
                .stream()
                .flatMap(Collection::stream)
                .anyMatch(keySpread -> isKeyAvailableInTenantRegion(keySpread, tenant, region));
        if (!isKeyAvailable) {
            throw new BadRequestException(String.format("Key %s is not available in %s tenant in %s region",
                    keyName, tenant.getDisplayName(), region.getName()));
        }
        return sshKey;
    }

    private boolean isKeyAvailableInTenantRegion(final SshKeySpread sshKeySpread, final Tenant tenant, final Region region) {
        return Objects.equals(sshKeySpread.getCloud(), tenant.getCloud())
                && Objects.equals(sshKeySpread.getTenantName(), tenant.getName())
                && Objects.equals(sshKeySpread.getRegionName(), region.getName());
    }

    private String determineShape(Region region, Tenant tenant, String requestedShape) {
        Region tenantRegion = tenant.getTenantRegionById(region.getRegionId())
                .orElseThrow(() -> new IllegalStateException(String.format("Tenant %s is not activated in %s region",
                        tenant.getDisplayName(), region.getName())));
        String shape = getShapeFromRegion(tenantRegion, requestedShape);
        if (StringUtils.isNotBlank(shape)) {
            return shape;
        }

        return getShapeFromRegion(region, requestedShape);
    }

    private String getShapeFromRegion(Region region, String requestedShape) {
        Map<String, String> shapeMapping = region.getShapeMapping();
        return shapeMapping.get(requestedShape);
    }

    private SdkInstances transferRunToAgent(Region region, Tenant tenant, Image image, SshKey key, String shape,
                                            RunInstanceRequest originalRequest, String owner) {
        String requestInitScript = "";
        String instanceChefUuid = UUID.randomUUID().toString();
        if (chefInfoService.isChefEnabled()) {
            Map<String, String> chefParams = new HashMap<>();
            chefParams.put(IChefInfoService.INSTALL_CHEF_CLIENT, "true");
            InitScript initScript = initScriptsProvider.provideInitScript(tenant.getDisplayName(), region.getName(), tenant.getCloud(),
                    chefParams, io.maestro3.chef.model.OsType.fromName(image.getOsType().name()));
            requestInitScript = initScriptsProvider.replaceInstanceParameters(initScript, chefParams,
                    instanceChefUuid);
        }
        OsType osType = image.getOsType();
        RunInstanceRequest request = RunInstanceRequest.builder()
                .withTenantName(tenant.getDisplayName())
                .withRegion(region.getName())
                .withInstanceName(originalRequest.getInstanceName())
                .withImageId(image.getName())
                .withShape(shape)
                .withStopAfter(originalRequest.getStopAfter())
                .withTerminateAfter(originalRequest.getTerminateAfter())
                .withOwner(owner)
                .withKeyName(OsType.WINDOWS == osType ? null : key.getName())
                .withCount(1)
                .withInsanceChefUuid(instanceChefUuid)
                .withInitScript(requestInitScript)
                .withInstallChefClient(originalRequest.isInstallChefClient())
                .withChefProfile(originalRequest.getChefProfile())
                .withAdditionalData(originalRequest.getAdditionalData())
                .withTags(originalRequest.getTags())
                .withIp(originalRequest.getIp())
                .build();

        List<SdkInstance> instances = new ArrayList<>();
        IM3Client agentClient = clientFactory.syncClient(region);
        for (int i = 0; i < originalRequest.getCount(); i++) {
            M3Result<SdkInstances> result = agentClient.resourceManager().runInstance(StaticPrincipal.getPrincipal(), request);
            SdkInstances instancesFromAgent = AgentResponseHandler.handleAgentResponse(result);
            if (chefInfoService.isChefEnabled() && StringUtils.isNotBlank(request.getChefProfile())) {
                IChefContext chefContext = chefContextFactory.getInstance(tenant.getDisplayName(), region.getName());
                validateChefRoleName(request, chefContext);
                try {
                    if (Objects.equals(tenant.getCloud(), SdkCloud.VMWARE.name())) {
                        //vmware databag will be created during audit processing
                        autoconfigurationFacade.saveChefInstances(request, request.getOwner(), region.getName(), region.getRegionId(),
                                tenant.getName(), tenant.getDisplayName(), chefContext, tenant.getCloud(), instancesFromAgent);
                    } else {
                        autoconfigurationFacade.autoconfigurationPostprocessing(request, request.getOwner(), region.getName(), region.getRegionId(),
                                tenant.getName(), tenant.getDisplayName(), chefContext, tenant.getCloud(), instancesFromAgent);
                    }
                } catch (Exception ex) {
                    LOG.error("Failed to process autoconfiguration for instance {}. Reason: {}",
                            instancesFromAgent.getSdkInstances().stream().map(SdkInstance::getInstanceId).collect(Collectors.joining(", ")), ex.getMessage());
                }
            }
            instances.addAll(instancesFromAgent.getSdkInstances());
        }
        return new SdkInstances(instances);
    }

    private void validateChefRoleName(RunInstanceRequest request, IChefContext chefContext) {
        String chefRoleName = request.getChefProfile();
        Set<String> configurationRoleNames = chefContext.getRoles().stream()
                .map(ChefRoleInfo::getRoleName)
                .collect(Collectors.toSet());
        if (!configurationRoleNames.contains(chefRoleName)) {
            throw new RuntimeException("Chef role not found for role name " + chefRoleName);
        }
    }

    private Map<String, String> setInstanceTags(final Tenant tenant, final Region region, final SdkInstance instance, final String instanceName) {
        final Map<String, String> instanceTags = instance.getTags().stream()
                .collect(Collectors.toMap(SdkResourceTag::getKey, SdkResourceTag::getValue));
        if (StringUtils.isBlank(instanceName)) {
            return instanceTags;
        }

        instanceTags.put("Name", instanceName);

        if (Objects.equals(tenant.getCloud(), SdkCloud.VMWARE.name())) {
            return instanceTags;
        }
        final UpdateTagsRequest updateTagsRequest = UpdateTagsRequest.builder()
                .withCloud(SdkCloud.fromValue(tenant.getCloud()))
                .withTenantName(tenant.getDisplayName())
                .withRegion(region.getName())
                .withInstanceId(instance.getInstanceId())
                .withTags(instanceTags)
                .withVolumeIds(new HashSet<>(instance.getVolumesIds()))
                .withOverwrite(true)
                .build();
        try {
            IM3Client agentClient = clientFactory.syncClient(region);
            M3Result<List<SdkResourceTagDto>> updateTagsResult = agentClient.resourceManager().updateTags(StaticPrincipal.getPrincipal(), updateTagsRequest);
            Optional<List<SdkResourceTagDto>> result = AgentResponseHandler.handleAgentResponse(
                    updateTagsResult, String.format("Failed to update %s instance tags", instance.getInstanceId()));
            if (result.isPresent()) {
                return Converter.Tag.convert(result.get());
            }
        } catch (Exception e) {
            LOG.error("Failed to update {} instance tags. Reason: {}", instance.getInstanceId(), e.getMessage());
        }
        return instanceTags;
    }

    private String resolveOwner(final RunInstanceRequest request, final String requester) {
        return Optional.ofNullable(request.getOwner()).orElse(requester);
    }

    private void scheduleInstancesExpiration(final Collection<Instance> instances, final RunInstanceRequest request) {
        Optional.ofNullable(request.getStopAfter())
                .ifPresent(hours -> scheduleInstancesExpiration(instances, hours, ScheduleAction.STOP));
        Optional.ofNullable(request.getTerminateAfter())
                .ifPresent(hours -> scheduleInstancesExpiration(instances, hours, ScheduleAction.DESTROY));

    }

    private void scheduleInstancesExpiration(final Collection<Instance> instances,
                                             final Integer expireAfterHours,
                                             final ScheduleAction action) {
        final Date expirationDate = new Date(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(expireAfterHours));
        instances.forEach(instance -> {
            try {
                scheduleInstanceExpiration(instance, expirationDate, action);
            } catch (Exception e) {
                LOG.error("Failed to schedule instance {} expiration action {}. Reason: {}", instance.getInstanceId(),
                        action, e.getMessage());
            }
        });
    }

    private void scheduleInstanceExpiration(final Instance instance, final Date experationDate, final ScheduleAction action) {
        final CreateScheduleParams params = new CreateScheduleParams()
                .withTenantDisplayName(instance.getTenantDisplayName())
                .withRegionName(instance.getRegionName())
                .withCloud(instance.getCloud())
                .withName(String.join("-", "Expiration", action.getActionId().toLowerCase(), instance.getInstanceId()))
                .withNextRun(experationDate.getTime())
                .withDescription("Instance expiration schedule")
                .withAction(action.getActionId())
                .withType(ScheduleType.EXPIRATION.name())
                .withOwner(instance.getOwner())
                .withInstances(Collections.singleton(instance.getInstanceId()));
        scheduleManagementService.createSchedule(params);
    }

    @Override
    public SdkInstances startInstance(final StartInstanceRequest startInstanceRequest) {
        return processInstanceAction(startInstanceRequest, (request, client) ->
                client.resourceManager().startInstance(StaticPrincipal.getPrincipal(), request));
    }

    @Override
    public SdkInstances stopInstance(final StopInstanceRequest stopInstanceRequest) {
        return processInstanceAction(stopInstanceRequest, (request, client) ->
                client.resourceManager().stopInstance(StaticPrincipal.getPrincipal(), request));
    }

    @Override
    public SdkInstances rebootInstance(final RebootInstanceRequest rebootInstanceRequest) {
        return processInstanceAction(rebootInstanceRequest, (request, client) ->
                client.resourceManager().rebootInstance(StaticPrincipal.getPrincipal(), request));
    }

    @Override
    public SdkInstances terminateInstance(final TerminateInstanceRequest terminateInstanceRequest) {
        return processInstanceAction(terminateInstanceRequest, (request, client) ->
                client.resourceManager().terminateInstance(StaticPrincipal.getPrincipal(), request));
    }

    private <R extends InstanceActionRequest> SdkInstances processInstanceAction(final R request,
                                                                                 final BiFunction<R, IM3Client, M3Result<SdkInstances>> action) {
        final Region region = regionService.findByNameOrThrowException(request.getRegion());
        tenantService.findByDisplayNameAndRegionIdOrThrowException(
                request.getTenantName(), region.getCloud(), region.getRegionId());
        try {
            final IM3Client agentClient = clientFactory.syncClient(region);
            final M3Result<SdkInstances> result = action.apply(request, agentClient);
            final SdkInstances sdkInstances = AgentResponseHandler.handleAgentResponse(result);
            updateInstancesState(sdkInstances);
            return sdkInstances;
        } catch (Exception e) {
            throw new ServerException("Failed to execute instance action. Reason: " + e.getMessage(), e);
        }
    }

    private void updateInstancesState(final SdkInstances sdkInstances) {
        sdkInstances.getSdkInstances().stream()
                .collect(Collectors.groupingBy(SdkInstance::getState, Collectors.mapping(SdkInstance::getInstanceId, Collectors.toSet())))
                .forEach((newState, instanceIds) -> instanceService.updateState(instanceIds, newState.name()));
    }
}
