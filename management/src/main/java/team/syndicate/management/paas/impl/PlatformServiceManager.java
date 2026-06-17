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

package team.syndicate.management.paas.impl;

import io.maestro3.schedule.engine.model.ScheduleType;
import io.maestro3.sdk.v3.client.IM3Client;
import io.maestro3.sdk.v3.core.M3Result;
import io.maestro3.sdk.v3.core.StaticPrincipal;
import io.maestro3.sdk.v3.model.backup.BackupResponse;
import io.maestro3.sdk.v3.request.backup.BackupRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.agent.IPrivateAgentConnectionSource;
import team.syndicate.entity.db.paas.PlatformServiceDefinition;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentInfo;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentType;
import team.syndicate.entity.db.paas.PlatformServiceEntry;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.schedule.ScheduleAction;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.paas.PlatformServiceDefinitionInfo;
import team.syndicate.entity.paas.PlatformServiceEntryInfo;
import team.syndicate.entity.paas.params.ActivatePlatformServiceParams;
import team.syndicate.entity.paas.params.BackupPlatformServiceParams;
import team.syndicate.entity.paas.params.DeactivatePlatformServiceParams;
import team.syndicate.entity.paas.params.ListPlatformServiceDefinitionsParams;
import team.syndicate.entity.paas.params.ListPlatformServiceEntriesParams;
import team.syndicate.entity.paas.params.RegisterPlatformServiceParams;
import team.syndicate.entity.schedule.params.CreateScheduleParams;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.agent.response.AgentResponseHandler;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.model.paas.PlatformServiceVariable;
import team.syndicate.management.paas.IPlatformServiceManager;
import team.syndicate.management.paas.deployment.IPlatformServiceDeploymentManager;
import team.syndicate.management.paas.deployment.provider.IPlatformServiceDeploymentManagerProvider;
import team.syndicate.management.schedule.IScheduleManagementService;
import team.syndicate.management.schedule.paas.SchedulePlatformServiceEntry;
import team.syndicate.management.service.IInstanceService;
import team.syndicate.management.service.IPlatformServiceDefinitionService;
import team.syndicate.management.service.IPlatformServiceEntryService;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ISettingService;
import team.syndicate.management.service.ITenantService;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.JsonUtils;
import team.syndicate.utils.StringUtils;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class PlatformServiceManager implements IPlatformServiceManager {

    private static final Logger LOG = LoggerFactory.getLogger(PlatformServiceManager.class);
    private static final Pattern SERVICE_NAME_PATTERN = Pattern.compile("[\\w_ \\-.]{3,50}");
    private static final String SERVICE_NAME_FORMAT_ERROR = """
            Service name must contain only characters, symbols: _-. and have size between 3 and 50
            """;
    private static final String SERVICE_ALREADY_EXIST_ERROR = "Service '%s' already exists";

    private final IPlatformServiceDefinitionService definitionService;
    private final IPlatformServiceEntryService entryService;
    private final IPlatformServiceDeploymentManagerProvider deploymentManagerProvider;
    private final ITenantService tenantService;
    private final IRegionService regionService;
    private final ISettingService settingService;
    private final IScheduleManagementService scheduleManagementService;
    private final IInstanceService instanceService;
    private final IAgentClientFactory agentClientFactory;

    @Autowired
    public PlatformServiceManager(IPlatformServiceDefinitionService definitionService,
                                  IPlatformServiceEntryService entryService,
                                  IPlatformServiceDeploymentManagerProvider deploymentManagerProvider,
                                  ITenantService tenantService,
                                  IRegionService regionService,
                                  ISettingService settingService,
                                  IScheduleManagementService scheduleManagementService,
                                  IInstanceService instanceService,
                                  IAgentClientFactory agentClientFactory) {
        this.definitionService = definitionService;
        this.entryService = entryService;
        this.deploymentManagerProvider = deploymentManagerProvider;
        this.tenantService = tenantService;
        this.regionService = regionService;
        this.settingService = settingService;
        this.scheduleManagementService = scheduleManagementService;
        this.instanceService = instanceService;
        this.agentClientFactory = agentClientFactory;
    }

    @Override
    public String registerPlatformService(final RegisterPlatformServiceParams params) {
        final String serviceName = params.getName();
        validateServiceName(serviceName);
        if (definitionService.isServiceExist(serviceName)) {
            throw new BadRequestException(String.format(SERVICE_ALREADY_EXIST_ERROR, serviceName));
        }

        final IPlatformServiceDeploymentManager deploymentManager = deploymentManagerProvider.provideDeploymentManager(params.getDeploymentType());
        final PlatformServiceDeploymentInfo deploymentInfo = deploymentManager.handleServiceRegistration(serviceName, params.getDeploymentParams());

        final PlatformServiceDefinition platformServiceDefinition = new PlatformServiceDefinition()
                .withName(serviceName)
                .withTitle(params.getTitle())
                .withSupportedClouds(params.getSupportedClouds())
                .withTenantDisplayName(params.isAllTenants() ? null : params.getTenantDisplayName())
                .withDescription(params.getDescription())
                .withDiscoverableUrl(params.getDiscoverableUrl())
                .withServiceDeploymentInfo(deploymentInfo)
                .withProductVersion(params.getProductVersion())
                .withCategories(params.getCategories())
                .withOperatingSystem(params.getOperatingSystem())
                .withDeliveryMethod(params.getDeliveryMethod())
                .withUsage(params.getUsage())
                .withSupport(params.getSupport());
        definitionService.save(platformServiceDefinition);
        return deploymentManager.buildRegistrationMessage(platformServiceDefinition);
    }

    private void validateServiceName(final String serviceName) {
        final Matcher matcher = SERVICE_NAME_PATTERN.matcher(serviceName);
        if (!matcher.matches()) {
            throw new BadRequestException(SERVICE_NAME_FORMAT_ERROR);
        }
    }

    @Override
    public PlatformServiceEntryInfo activateService(final ActivatePlatformServiceParams params) {
        final Region region = regionService.findByName(params.getRegionName())
                .orElseThrow(() -> ResourceNotFoundException.region(params.getRegionName()));
        final Tenant tenant = tenantService.findByDisplayNameAndRegionIdOrThrowException(params.getTenantDisplayName(), params.getCloud(), region.getRegionId());
        final PlatformServiceDefinition platformServiceDefinition = definitionService.findByNameAndTenant(params.getServiceName(), tenant)
                .orElseThrow(() -> new ResourceNotFoundException(String.format("Platform service %s not found for tenant %s in %s cloud",
                        params.getServiceName(), tenant.getDisplayName(), tenant.getCloud())));

        beforeActivation(tenant, region, platformServiceDefinition, params.getVariables());
        final PlatformServiceDeploymentInfo serviceDeploymentInfo = platformServiceDefinition.getServiceDeploymentInfo();
        final PlatformServiceDeploymentType providerType = serviceDeploymentInfo.getProviderType();
        final IPlatformServiceDeploymentManager deploymentManager = deploymentManagerProvider.provideDeploymentManager(providerType);

        final PlatformServiceEntry serviceEntry = deploymentManager.activateService(tenant, region, serviceDeploymentInfo.getProviderParams(),
                params.getVariables(), params.getRequester(), platformServiceDefinition.getName());
        entryService.save(serviceEntry);
        afterActivation(serviceEntry);
        scheduleServiceDeactivation(serviceEntry, params.getExpireAfterHours());
        return deploymentManager.convertEntryInfo(serviceEntry);
    }

    private void beforeActivation(final Tenant tenant, final Region region, final PlatformServiceDefinition serviceDefinition,
                                  final Map<String, TerraformUserVariable> variables) {
        Optional<List<String>> paasPreActivationHandlers = settingService.getValue(SettingConstants.PAAS_PRE_ACTIVATION_HANDLERS);
        if (paasPreActivationHandlers.isEmpty()) {
            return;
        }

        final List<String> handlers = paasPreActivationHandlers.get();
        final ActivatePaasHandlerBody body = new ActivatePaasHandlerBody()
                .withTenantName(tenant.getName())
                .withTenantDisplayName(tenant.getDisplayName())
                .withRegionName(region.getName())
                .withCloud(tenant.getCloud())
                .withServiceName(serviceDefinition.getName())
                .withVariables(variables);
        final String jsonBody = JsonUtils.convertToJson(body);
        try (HttpClient client = HttpClient.newHttpClient()) {
            for (String handler : handlers) {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(handler))
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .build();
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() != HttpURLConnection.HTTP_OK) {
                    throw new RuntimeException("Platform service activation was not allowed. Details: " + response.body());
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to approve platform service activation", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Failed to approve platform service activation", e);
        }
    }

    private void afterActivation(final PlatformServiceEntry serviceEntry) {
        Optional<List<String>> afterActivationObservers = settingService.getValue(SettingConstants.PAAS_AFTER_ACTIVATION_OBSERVERS);
        if (afterActivationObservers.isEmpty()) {
            return;
        }

        final List<String> handlers = afterActivationObservers.get();
        try (HttpClient client = HttpClient.newHttpClient()) {
            for (String handler : handlers) {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(handler))
                        .POST(HttpRequest.BodyPublishers.ofString(serviceEntry.getServiceEntryId()))
                        .build();
                client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
            }
        }
    }

    private void scheduleServiceDeactivation(final PlatformServiceEntry serviceEntry,
                                             final int expireAfterHours) {
        if (expireAfterHours <= 0) {
            return;
        }

        final Date nextRun = new Date(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(expireAfterHours));
        final CreateScheduleParams params = new CreateScheduleParams()
                .withTenantDisplayName(serviceEntry.getTenantDisplayName())
                .withRegionName(serviceEntry.getRegionName())
                .withCloud(serviceEntry.getCloud())
                .withName(String.join("-", serviceEntry.getServiceName(), serviceEntry.getServiceEntryId()))
                .withNextRun(nextRun.getTime())
                .withDescription("Service entry expiration schedule")
                .withAction(ScheduleAction.DESTROY.name())
                .withType(ScheduleType.EXPIRATION.name())
                .withOwner(serviceEntry.getOwner())
                .withServiceEntryId(serviceEntry.getServiceEntryId());
        scheduleManagementService.createSchedule(params);
    }

    @Override
    public Collection<PlatformServiceVariable> getServiceVariables(final String serviceName) {
        final PlatformServiceDefinition platformServiceDefinition = definitionService.findByName(serviceName)
                .orElseThrow(() -> new ResourceNotFoundException("Platform service", serviceName));
        final PlatformServiceDeploymentInfo serviceDeploymentInfo = platformServiceDefinition.getServiceDeploymentInfo();
        final PlatformServiceDeploymentType providerType = serviceDeploymentInfo.getProviderType();
        final IPlatformServiceDeploymentManager deploymentManager = deploymentManagerProvider.provideDeploymentManager(providerType);
        return deploymentManager.getServiceVariables(serviceDeploymentInfo.getProviderParams());
    }

    @Override
    public Collection<PlatformServiceEntryInfo> listServiceEntries(final ListPlatformServiceEntriesParams params) {
        Collection<PlatformServiceEntry> serviceEntries = getServiceEntries(params);
        if (CollectionUtils.isEmpty(serviceEntries)) {
            return Collections.emptyList();
        }

        final Collection<PlatformServiceEntryInfo> result = new ArrayList<>(serviceEntries.size());
        final Map<PlatformServiceDeploymentType, List<PlatformServiceEntry>> serviceEntriesByDeploymentType = serviceEntries.stream()
                .collect(Collectors.groupingBy(serviceEntry -> serviceEntry.getDeploymentInfo().getProviderType()));
        for (Map.Entry<PlatformServiceDeploymentType, List<PlatformServiceEntry>> mapEntry : serviceEntriesByDeploymentType.entrySet()) {
            final PlatformServiceDeploymentType providerType = mapEntry.getKey();
            final IPlatformServiceDeploymentManager deploymentManager = deploymentManagerProvider.provideDeploymentManager(providerType);
            final Collection<PlatformServiceEntryInfo> populatedServiceEntries = deploymentManager.getServiceEntryInfos(mapEntry.getValue());
            result.addAll(populatedServiceEntries);
        }
        return result;
    }

    private Collection<PlatformServiceEntry> getServiceEntries(final ListPlatformServiceEntriesParams params) {
        final Region region = params.getRegion();
        final Tenant tenant = params.getTenant();
        final String owner = params.getOwner();
        final String serviceName = params.getServiceName();
        final String serviceEntryId = params.getServiceEntryId();

        if (StringUtils.isNotBlank(serviceEntryId)) {
            final PlatformServiceEntry serviceEntry = findServiceEntry(region, tenant, serviceEntryId);
            validateServiceEntryOwner(serviceEntry, owner);
            return Collections.singleton(serviceEntry);
        }
        return entryService.find(region, tenant, serviceName, owner);
    }

    private void validateServiceEntryOwner(final PlatformServiceEntry serviceEntry, final String owner) {
        final boolean belongsToSpecifiedUser = Optional.ofNullable(owner)
                .map(specifiedOwner -> serviceEntry.getOwner().equals(specifiedOwner))
                .orElse(true);
        if (!belongsToSpecifiedUser) {
            throw new BadRequestException(String.format("Platform service entry with ID %s belongs to another user", serviceEntry.getServiceEntryId()));
        }
    }

    @Override
    public Collection<PlatformServiceDefinitionInfo> listServiceDefinitions(final ListPlatformServiceDefinitionsParams params) {
        final Collection<PlatformServiceDefinition> serviceDefinitions = getServiceDefinitions(params);
        if (CollectionUtils.isEmpty(serviceDefinitions)) {
            return Collections.emptyList();
        }

        final Collection<PlatformServiceDefinitionInfo> result = new ArrayList<>(serviceDefinitions.size());
        final Map<PlatformServiceDeploymentType, List<PlatformServiceDefinition>> serviceDefinitionsByDeploymentType = serviceDefinitions.stream()
                .collect(Collectors.groupingBy(serviceDefinition -> serviceDefinition.getServiceDeploymentInfo().getProviderType()));
        for (Map.Entry<PlatformServiceDeploymentType, List<PlatformServiceDefinition>> mapEntry : serviceDefinitionsByDeploymentType.entrySet()) {
            final PlatformServiceDeploymentType providerType = mapEntry.getKey();
            final IPlatformServiceDeploymentManager deploymentManager = deploymentManagerProvider.provideDeploymentManager(providerType);
            final Collection<PlatformServiceDefinitionInfo> populatedServiceEntries = deploymentManager.getServiceDefinitionInfos(mapEntry.getValue());
            result.addAll(populatedServiceEntries);
        }
        return result;
    }

    private Collection<PlatformServiceDefinition> getServiceDefinitions(final ListPlatformServiceDefinitionsParams params) {
        final Tenant tenant = params.getTenant();
        final String serviceName = params.getServiceName();
        final PlatformServiceDeploymentType deploymentType = params.getDeploymentType();

        return Optional.ofNullable(tenant)
                .map(providedTenant -> definitionService.findByTenant(providedTenant, deploymentType))
                .orElseGet(() -> definitionService.findByServiceName(serviceName, deploymentType)
                        .map(Collections::singleton)
                        .orElse(Collections.emptySet()));
    }

    @Override
    public void deactivateService(final DeactivatePlatformServiceParams params) {
        final Region region = params.getRegion();
        final Tenant tenant = params.getTenant();
        final String serviceEntryId = params.getServiceEntryId();

        final PlatformServiceEntry serviceEntry = findServiceEntry(region, tenant, serviceEntryId);
        deactivateService(serviceEntry, params.getRequester());
    }

    @Override
    public void deactivateService(final SchedulePlatformServiceEntry serviceEntry, final String requester) {
        deactivateService(serviceEntry.entry(), requester);
    }

    private void deactivateService(final PlatformServiceEntry serviceEntry, final String requester) {
        final PlatformServiceDeploymentType providerType = serviceEntry.getDeploymentInfo().getProviderType();
        final IPlatformServiceDeploymentManager deploymentManager = deploymentManagerProvider.provideDeploymentManager(providerType);
        deploymentManager.deactivateService(serviceEntry, requester);
    }

    private PlatformServiceEntry findServiceEntry(final Region region, final Tenant tenant, final String serviceEntryId) {
        return entryService.findById(region, tenant, serviceEntryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Platform service entry with ID %s in %s cloud %s tenant not found",
                                serviceEntryId, tenant.getCloud(), tenant.getDisplayName())));
    }

    @Override
    public String unregisterPlatformService(final String serviceName) {
        final PlatformServiceDefinition platformServiceDefinition = definitionService.findByName(serviceName)
                .orElseThrow(() -> new ResourceNotFoundException("Platform service", serviceName));
        final PlatformServiceDeploymentType providerType = platformServiceDefinition.getServiceDeploymentInfo().getProviderType();
        final IPlatformServiceDeploymentManager deploymentManager = deploymentManagerProvider.provideDeploymentManager(providerType);
        final boolean serviceEntryExists = entryService.isServiceActivationExist(platformServiceDefinition.getName());
        deploymentManager.unregisterService(platformServiceDefinition, serviceEntryExists);
        definitionService.delete(platformServiceDefinition);
        LOG.info("Platform service {} definition was deleted", platformServiceDefinition.getName());
        return String.format("Service with name %s had been removed successfully", platformServiceDefinition.getName());
    }

    @Override
    public List<BackupResponse> backupPlatformService(final BackupPlatformServiceParams params) {
        final Region region = params.region();
        final Tenant tenant = params.tenant();
        final String serviceEntryId = params.serviceEntryId();
        final String backupServer = params.backupServer();

        instanceService.assertInstanceExists(tenant.getName(), backupServer);
        final PlatformServiceEntry serviceEntry = findServiceEntry(region, tenant, serviceEntryId);
        final PlatformServiceDeploymentType providerType = serviceEntry.getDeploymentInfo().getProviderType();
        final IPlatformServiceDeploymentManager deploymentManager = deploymentManagerProvider.provideDeploymentManager(providerType);
        final BackupRequest backupRequest = deploymentManager.buildBackupRequest(serviceEntry, backupServer);
        final IPrivateAgentConnectionSource agentConnectionSource = deploymentManager.choosePrivateAgent(serviceEntry, region);
        final IM3Client agentClient = agentClientFactory.syncClient(agentConnectionSource);
        final M3Result<List<BackupResponse>> result = agentClient.platformServiceManager()
                .executeBackup(StaticPrincipal.getPrincipal(), backupRequest);
        return AgentResponseHandler.handleAgentResponse(result);
    }

    public static final class ActivatePaasHandlerBody {
        private String tenantName;
        private String tenantDisplayName;
        private String regionName;
        private String cloud;
        private String serviceName;
        private Map<String, TerraformUserVariable> variables;

        public ActivatePaasHandlerBody withTenantName(String tenantName) {
            this.tenantName = tenantName;
            return this;
        }

        public ActivatePaasHandlerBody withTenantDisplayName(String tenantDisplayName) {
            this.tenantDisplayName = tenantDisplayName;
            return this;
        }

        public ActivatePaasHandlerBody withRegionName(String regionName) {
            this.regionName = regionName;
            return this;
        }

        public ActivatePaasHandlerBody withCloud(String cloud) {
            this.cloud = cloud;
            return this;
        }

        public ActivatePaasHandlerBody withServiceName(String serviceName) {
            this.serviceName = serviceName;
            return this;
        }

        public ActivatePaasHandlerBody withVariables(Map<String, TerraformUserVariable> variables) {
            this.variables = variables;
            return this;
        }

        public String getTenantName() {
            return tenantName;
        }

        public String getTenantDisplayName() {
            return tenantDisplayName;
        }

        public String getRegionName() {
            return regionName;
        }

        public String getCloud() {
            return cloud;
        }

        public String getServiceName() {
            return serviceName;
        }

        public Map<String, TerraformUserVariable> getVariables() {
            return variables;
        }
    }
}
