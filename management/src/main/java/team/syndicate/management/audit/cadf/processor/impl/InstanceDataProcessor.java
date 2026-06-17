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

package team.syndicate.management.audit.cadf.processor.impl;

import io.maestro3.cadf.converter.ICadfConverter;
import io.maestro3.cadf.model.CadfActions;
import io.maestro3.cadf.model.CadfAuditEvent;
import io.maestro3.cadf.model.CadfResourceTypes;
import io.maestro3.chef.client.context.IChefContext;
import io.maestro3.chef.client.context.IChefContextFactory;
import io.maestro3.chef.model.ChefInstance;
import io.maestro3.chef.service.IAutoconfigurationFacade;
import io.maestro3.chef.service.IChefInfoService;
import io.maestro3.chef.service.IChefInstanceService;
import io.maestro3.chef.service.IResourceIdGenerator;
import io.maestro3.sdk.v3.client.IM3Client;
import io.maestro3.sdk.v3.core.M3Result;
import io.maestro3.sdk.v3.core.StaticPrincipal;
import io.maestro3.sdk.v3.model.SdkCloud;
import io.maestro3.sdk.v3.model.audit.AuditEventGroupType;
import io.maestro3.sdk.v3.model.instance.SdkResourceTagDto;
import io.maestro3.sdk.v3.request.tag.UpdateTagsRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.cadf.CadfInstanceData;
import team.syndicate.entity.db.instance.Instance;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.agent.response.AgentResponseHandler;
import team.syndicate.management.audit.cadf.processor.ICadfEventProcessor;
import team.syndicate.management.constant.OwnershipConstants;
import team.syndicate.management.exception.UpdateException;
import team.syndicate.management.service.IInstanceService;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ITenantService;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Component
public class InstanceDataProcessor implements ICadfEventProcessor {

    private static final Logger LOG = LoggerFactory.getLogger(InstanceDataProcessor.class);

    private static final Collection<String> DELETE_INSTANCE_EVENTS = Set.of(
            CadfActions.delete().getRelativeUri(),
            CadfActions.lose().getRelativeUri());

    private final ICadfConverter<CadfInstanceData> cadfConverter;
    private final IInstanceService instanceService;
    private final IRegionService regionService;
    private final ITenantService tenantService;
    private final IResourceIdGenerator resourceIdGenerator;
    private final IChefInstanceService chefInstanceService;
    private final IChefInfoService chefInfoService;
    private final IAutoconfigurationFacade autoconfigurationFacade;
    private final IChefContextFactory chefContextFactory;
    private final IAgentClientFactory clientFactory;

    @Autowired
    public InstanceDataProcessor(ICadfConverter<CadfInstanceData> cadfConverter,
                                 IInstanceService instanceService,
                                 IRegionService regionService,
                                 ITenantService tenantService,
                                 IResourceIdGenerator resourceIdGenerator,
                                 IChefInstanceService chefInstanceService,
                                 IChefInfoService chefInfoService,
                                 IAutoconfigurationFacade autoconfigurationFacade,
                                 IChefContextFactory chefContextFactory,
                                 IAgentClientFactory clientFactory) {
        this.cadfConverter = cadfConverter;
        this.instanceService = instanceService;
        this.regionService = regionService;
        this.tenantService = tenantService;
        this.resourceIdGenerator = resourceIdGenerator;
        this.chefInstanceService = chefInstanceService;
        this.chefInfoService = chefInfoService;
        this.autoconfigurationFacade = autoconfigurationFacade;
        this.chefContextFactory = chefContextFactory;
        this.clientFactory = clientFactory;
    }

    @Override
    public String getEventGroup() {
        return AuditEventGroupType.INSTANCE_DATA.getGroupTypeName();
    }

    @Override
    public String getTargetType() {
        return CadfResourceTypes.compute().machine().vm().getRelativeUri();
    }

    @Override
    public void processEvent(final CadfAuditEvent cadfEvent) {
        LOG.debug("Processing CADF event: action={}, target={}", cadfEvent.getAction(), cadfEvent.getTarget());
        final CadfInstanceData instanceData = cadfConverter.unconvert(cadfEvent);
        final Instance instanceModel = instanceData.instanceModel();
        LOG.debug("Converted CADF event to instance model: instanceId={}, tenant={}, region={}", 
                instanceModel.getInstanceId(), instanceModel.getTenantName(), instanceModel.getRegionName());
        if (DELETE_INSTANCE_EVENTS.contains(cadfEvent.getAction())) {
            deleteInstance(instanceModel);
        } else {
            final Optional<Instance> dbInstance = instanceService.findById(instanceModel.getInstanceId());
            if (dbInstance.isEmpty()) {
                LOG.info("Instance {} not found in DB, creating new entry", instanceModel.getInstanceId());
                createInstance(instanceModel);
            } else {
                LOG.debug("Instance {} found in DB, proceeding with update", instanceModel.getInstanceId());
                updateInstance(dbInstance.get(), instanceModel);
                processChefDatabagUpdate(instanceModel);
            }
        }
    }

    private void processChefDatabagUpdate(Instance instanceModel) {
        if (!chefInfoService.isChefEnabled()) {
            LOG.debug("Chef is not enabled, skipping databag update for instanceId={}", instanceModel.getInstanceId());
            return;
        }
        String regionName = instanceModel.getRegionName();
        String instanceId = instanceModel.getInstanceId();
        String tenantName = instanceModel.getTenantName();
        String tenantDisplayName = instanceModel.getTenantDisplayName();
        String resId = resourceIdGenerator.generate(tenantName, regionName, instanceId);
        LOG.debug("Looking up Chef instance by resourceId={} for instanceId={}", resId, instanceId);
        ChefInstance instanceByResourceId = chefInstanceService.getInstanceByResourceId(resId);
        if (instanceByResourceId == null) {
            LOG.debug("No Chef instance found for resourceId={}, skipping databag update", resId);
            return;
        }
        String cloud = instanceByResourceId.getCloud();
        if (!Objects.equals(cloud, SdkCloud.VMWARE.name())) {
            LOG.debug("Chef instance cloud={} is not VMware, skipping databag update for instanceId={}", cloud, instanceId);
            return;
        }
        LOG.info("Processing Chef databag creation for instanceId={}, tenant={}, region={}", instanceId, tenantName, regionName);
        try {
            IChefContext chefContext = chefContextFactory.getInstance(tenantDisplayName, regionName);
            autoconfigurationFacade.processDatabagCreation(chefContext, tenantName, tenantDisplayName,
                    regionName, cloud, instanceByResourceId, instanceByResourceId.getOwner());
        } catch (Exception e) {
            LOG.error("Failed to process Chef databag creation for instanceId={}. Reason: {}", instanceId, e.getMessage());
        }
    }

    private void deleteInstance(final Instance instanceModel) {
        LOG.info("Deleting instance: instanceId={}, tenant={}, region={}",
                instanceModel.getInstanceId(), instanceModel.getTenantDisplayName(), instanceModel.getRegionName());
        final boolean deleted = instanceService.delete(instanceModel.getTenantDisplayName(),
                instanceModel.getRegionName(), instanceModel.getInstanceId());
        LOG.info("Instance {} deletion status: {}", instanceModel.getInstanceId(), deleted);
        processChefCleanup(instanceModel);
    }

    private void processChefCleanup(Instance instanceModel) {
        if (!chefInfoService.isChefEnabled()) {
            LOG.debug("Chef is not enabled, skipping Chef cleanup for instanceId={}", instanceModel.getInstanceId());
            return;
        }
        String regionName = instanceModel.getRegionName();
        String instanceId = instanceModel.getInstanceId();
        String tenantName = instanceModel.getTenantName();
        String resId = resourceIdGenerator.generate(tenantName, regionName, instanceId);
        LOG.debug("Looking up Chef instance for cleanup by resourceId={}, instanceId={}", resId, instanceId);
        ChefInstance instanceByResourceId = chefInstanceService.getInstanceByResourceId(resId);
        if (instanceByResourceId != null) {
            LOG.info("Cleaning up Chef node for instanceId={}, resourceId={}", instanceId, resId);
            try {
                autoconfigurationFacade.cleanChef(instanceByResourceId);
            } catch (Exception e) {
                LOG.error("Failed to clean Chef node for instanceId={}. Reason: {}", instanceId, e.getMessage());
            }
        } else {
            LOG.debug("No Chef instance found for resourceId={}, skipping Chef cleanup", resId);
        }
    }

    private void createInstance(final Instance instanceModel) {
        final String tenantDisplayName = instanceModel.getTenantDisplayName();
        final String regionName = instanceModel.getRegionName();
        LOG.debug("Resolving region and tenant for new instance: tenantDisplayName={}, region={}", tenantDisplayName, regionName);
        final Region region = regionService.findByNameOrThrowException(regionName);
        final Tenant tenant = tenantService.findByDisplayNameAndRegionIdOrThrowException(tenantDisplayName,
                region.getCloud(), region.getRegionId());
        final Instance newInstance = new Instance()
                .withInstanceId(instanceModel.getInstanceId())
                .withInstanceName(instanceModel.getInstanceName())
                .withCloud(tenant.getCloud())
                .withTenantName(tenant.getName())
                .withTenantDisplayName(tenant.getDisplayName())
                .withRegionName(region.getName())
                .withOwner(OwnershipConstants.UNKNOWN_OWNER)
                .withState(instanceModel.getState())
                .withPrivateDnsName(instanceModel.getPrivateDnsName())
                .withPrivateIp(instanceModel.getPrivateIp())
                .withPublicIp(instanceModel.getPublicIp())
                .withPublicDnsName(instanceModel.getPublicDnsName())
                .withTags(instanceModel.getTags());
        instanceService.save(newInstance);
        LOG.info("New instance {} discovered for tenant {} in region {}", newInstance.getInstanceId(), tenant.getName(),
                region.getName());
    }

    private void updateInstance(final Instance dbInstance, final Instance instanceModel) {
        LOG.debug("Updating instance: instanceId={}, tenant={}, region={}", 
                dbInstance.getInstanceId(), dbInstance.getTenantDisplayName(), dbInstance.getRegionName());
        if (!dbInstance.getTenantDisplayName().equalsIgnoreCase(instanceModel.getTenantDisplayName())
                || !dbInstance.getRegionName().equalsIgnoreCase(instanceModel.getRegionName())) {
            throw new UpdateException("Got instance with duplicated ID " + instanceModel.getInstanceId());
        }

        boolean updateNeeded = false;
        if (!Objects.equals(dbInstance.getTags(), instanceModel.getTags())) {
            dbInstance.withTags(instanceModel.getTags());
            updateNeeded = true;
        }
        if (!Objects.equals(dbInstance.getState(), instanceModel.getState())) {
            dbInstance.withState(instanceModel.getState());
            updateNeeded = true;
        }
        if (!Objects.equals(dbInstance.getPrivateDnsName(), instanceModel.getPrivateDnsName())) {
            dbInstance.withPrivateDnsName(instanceModel.getPrivateDnsName());
            updateNeeded = true;
        }
        if (!Objects.equals(dbInstance.getPublicIp(), instanceModel.getPublicIp())) {
            dbInstance.withPublicIp(instanceModel.getPublicIp());
            updateNeeded = true;
        }
        if (!Objects.equals(dbInstance.getPrivateIp(), instanceModel.getPrivateIp())) {
            dbInstance.withPrivateIp(instanceModel.getPrivateIp());
            updateNeeded = true;
        }
        if (!Objects.equals(dbInstance.getPublicDnsName(), instanceModel.getPublicDnsName())) {
            dbInstance.withPublicDnsName(instanceModel.getPublicDnsName());
            updateNeeded = true;
        }

        if (Objects.equals(dbInstance.getCloud(), SdkCloud.VMWARE.name())) {
            updateInstanceTags(dbInstance);
        }

        if (updateNeeded) {
            instanceService.save(dbInstance);
            LOG.info("Updated info for instance {}", dbInstance.getInstanceId());
        } else {
            LOG.debug("No changes detected for instance {}, skipping update", dbInstance.getInstanceId());
        }
    }

    private void updateInstanceTags(Instance dbInstance) {
        LOG.debug("Updating tags for VMware instance: instanceId={}, tenant={}, region={}", 
                dbInstance.getInstanceId(), dbInstance.getTenantDisplayName(), dbInstance.getRegionName());
        Map<String, String> tags = dbInstance.getTags();
        final UpdateTagsRequest updateTagsRequest = UpdateTagsRequest.builder()
                .withCloud(SdkCloud.fromValue(dbInstance.getCloud()))
                .withTenantName(dbInstance.getTenantDisplayName())
                .withRegion(dbInstance.getRegionName())
                .withInstanceId(dbInstance.getInstanceId())
                .withTags(tags)
                .withOverwrite(true)
                .build();
        try {
            Optional<Region> regionOptional = regionService.findByName(dbInstance.getRegionName());
            IM3Client agentClient = clientFactory.syncClient(regionOptional.orElseThrow(
                    () -> new IllegalStateException("Region not found: " + dbInstance.getRegionName())));
            M3Result<List<SdkResourceTagDto>> updateTagsResult = agentClient.resourceManager().updateTags(StaticPrincipal.getPrincipal(), updateTagsRequest);
            Optional<List<SdkResourceTagDto>> result = AgentResponseHandler.handleAgentResponse(
                    updateTagsResult, String.format("Failed to update %s instance tags", dbInstance.getInstanceId()));
            LOG.debug("Tags update result for instanceId={}: present={}", dbInstance.getInstanceId(), result.isPresent());
        } catch (Exception e) {
            LOG.error("Failed to update {} instance tags. Reason: {}", dbInstance.getInstanceId(), e.getMessage());
        }
    }
}
