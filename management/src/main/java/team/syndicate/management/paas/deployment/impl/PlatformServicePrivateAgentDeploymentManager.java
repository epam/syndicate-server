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

package team.syndicate.management.paas.deployment.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import io.maestro3.sdk.v3.client.IM3Client;
import io.maestro3.sdk.v3.core.M3Result;
import io.maestro3.sdk.v3.core.StaticPrincipal;
import io.maestro3.sdk.v3.model.SdkCloud;
import io.maestro3.sdk.v3.model.paas.SdkPlatformServiceEntry;
import io.maestro3.sdk.v3.model.terraform.template.SdkTerraformTemplateVariable;
import io.maestro3.sdk.v3.model.terraform.template.VariableType;
import io.maestro3.sdk.v3.request.backup.BackupRequest;
import io.maestro3.sdk.v3.request.paas.ActivatePlatformServiceRequest;
import io.maestro3.sdk.v3.request.paas.DeactivatePlatformServiceRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.agent.IPrivateAgentConnectionSource;
import team.syndicate.entity.cadf.CadfPrivateAgentServiceAction;
import team.syndicate.entity.cadf.CadfPrivateAgentServiceDefinitionEvent;
import team.syndicate.entity.cadf.CadfPrivateAgentServiceEntryEvent;
import team.syndicate.entity.db.agent.PrivateAgentInfo;
import team.syndicate.entity.db.paas.PlatformServiceDefinition;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentInfo;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentType;
import team.syndicate.entity.db.paas.PlatformServiceEntry;
import team.syndicate.entity.db.paas.PlatformServiceEntryState;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.paas.PlatformServiceDefinitionInfo;
import team.syndicate.entity.paas.PlatformServiceEntryInfo;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.model.paas.PlatformServiceVariable;
import team.syndicate.management.paas.deployment.IPlatformServicePrivateAgentDeploymentManager;
import team.syndicate.management.service.IPlatformServiceDefinitionService;
import team.syndicate.management.service.IPlatformServiceEntryService;
import team.syndicate.management.service.IPrivateAgentService;
import team.syndicate.management.terraform.variable.ITerraformVariableGenerationHandler;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;
import team.syndicate.terraform.engine.terraform.variable.prefix.IInputFilterVariablePrefixHandler;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.JsonUtils;
import team.syndicate.utils.StringUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PlatformServicePrivateAgentDeploymentManager extends AbstractPlatformServiceSupportVariableGenerationManager
        implements IPlatformServicePrivateAgentDeploymentManager {

    private static final Logger LOG = LoggerFactory.getLogger(PlatformServicePrivateAgentDeploymentManager.class);

    private final IPrivateAgentService agentService;
    private final IAgentClientFactory agentClientFactory;
    private final IPlatformServiceDefinitionService definitionService;
    private final IPlatformServiceEntryService entryService;

    @Autowired
    public PlatformServicePrivateAgentDeploymentManager(IPrivateAgentService agentService,
                                                        IAgentClientFactory agentClientFactory,
                                                        IPlatformServiceDefinitionService definitionService,
                                                        IPlatformServiceEntryService entryService,
                                                        ITerraformVariableGenerationHandler variableGenerationHandler,
                                                        List<IInputFilterVariablePrefixHandler> inputFilterHandlers) {
        super(variableGenerationHandler, inputFilterHandlers);
        this.agentService = agentService;
        this.agentClientFactory = agentClientFactory;
        this.definitionService = definitionService;
        this.entryService = entryService;
    }

    @Override
    public PlatformServiceDeploymentInfo handleServiceRegistration(final String serviceName,
                                                                   final Map<String, String> deploymentParams) {
        throw new UnsupportedOperationException("Private agent service registration handles via CADF events");
    }

    @Override
    public String buildRegistrationMessage(final PlatformServiceDefinition platformServiceDefinition) {
        throw new UnsupportedOperationException("Private agent service registration handles via CADF events");
    }

    @Override
    public PlatformServiceEntry handleServiceActivation(final Tenant tenant, final Region region,
                                                        final Map<String, String> providerParams,
                                                        final Map<String, TerraformUserVariable> userVariables,
                                                        final String requester, final String serviceName) {
        final String privateAgentId = providerParams.get(PlatformServiceDeploymentInfo.Fields.PRIVATE_AGENT_ID);
        final PrivateAgentInfo privateAgent = agentService.findByAgentId(privateAgentId)
                .orElseThrow(() -> new ResourceNotFoundException("Private agent", privateAgentId));
        final IM3Client agentClient = agentClientFactory.syncClient(privateAgent);
        final Map<String, SdkTerraformTemplateVariable> convertedVariables = convertVariables(userVariables);
        final ActivatePlatformServiceRequest activateServiceRequest = ActivatePlatformServiceRequest.builder()
                .withServiceName(serviceName)
                .withCloud(SdkCloud.fromValue(tenant.getCloud()))
                .withTenantName(tenant.getDisplayName())
                .withRegion(region.getName())
                .withVariables(convertedVariables)
                .build();
        final M3Result<SdkPlatformServiceEntry> result = agentClient.platformServiceManager()
                .activate(StaticPrincipal.getPrincipal(), activateServiceRequest);
        final String error = result.getError();
        if (StringUtils.isNotBlank(error)) {
            throw new RuntimeException(error);
        }

        final SdkPlatformServiceEntry sdkPlatformServiceEntry = result.getModel();
        return buildServiceEntry(tenant, region, privateAgent, sdkPlatformServiceEntry, requester);
    }

    @Override
    public PlatformServiceEntryInfo convertEntryInfo(final PlatformServiceEntry platformServiceEntry) {
        return new PlatformServiceEntryInfo(platformServiceEntry.getServiceName(), platformServiceEntry.getServiceEntryId(),
                platformServiceEntry.getState(), null, platformServiceEntry.getServiceUrl());
    }

    private Map<String, SdkTerraformTemplateVariable> convertVariables(final Map<String, TerraformUserVariable> userVariables) {
        if (CollectionUtils.isEmpty(userVariables)) {
            return Collections.emptyMap();
        }
        return userVariables.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> convertVariable(entry.getValue())));
    }

    private SdkTerraformTemplateVariable convertVariable(final TerraformUserVariable variable) {
        final SdkTerraformTemplateVariable convertedVariable = new SdkTerraformTemplateVariable();
        convertedVariable.setName(variable.getName());
        convertedVariable.setValue(variable.getValue());
        VariableType type = Converter.Terraform.convertToSdk(variable.getType());
        convertedVariable.setType(type);
        return convertedVariable;
    }

    private PlatformServiceEntry buildServiceEntry(final Tenant tenant, final Region region,
                                                   final PrivateAgentInfo privateAgentInfo,
                                                   final SdkPlatformServiceEntry sdkPlatformServiceEntry,
                                                   final String requester) {
        final PlatformServiceDeploymentInfo deploymentInfo = new PlatformServiceDeploymentInfo()
                .withProviderType(PlatformServiceDeploymentType.PRIVATE_AGENT)
                .withProviderParams(Map.of(
                        PlatformServiceDeploymentInfo.Fields.PRIVATE_AGENT_ID, privateAgentInfo.getAgentId(),
                        PlatformServiceDeploymentInfo.Fields.PRIVATE_AGENT_SERVICE_ENTRY_ID, sdkPlatformServiceEntry.getId()
                ));
        return new PlatformServiceEntry()
                .withServiceName(sdkPlatformServiceEntry.getServiceName())
                .withDeploymentInfo(deploymentInfo)
                .withCloud(tenant.getCloud())
                .withTenantName(tenant.getName())
                .withTenantDisplayName(tenant.getDisplayName())
                .withRegionName(region.getName())
                .withServiceUrl(sdkPlatformServiceEntry.getServiceUrl())
                .withOwner(requester)
                .withState(PlatformServiceEntryState.valueOf(sdkPlatformServiceEntry.getState()));
    }

    @Override
    public Collection<PlatformServiceVariable> getDeclaredServiceVariables(final Map<String, String> providerParams) {
        final String serviceVariablesJson = providerParams.get(PlatformServiceDeploymentInfo.Fields.SERVICE_VARIABLES);
        if (StringUtils.isBlank(serviceVariablesJson)) {
            return Collections.emptyList();
        }

        final Collection<SdkTerraformTemplateVariable> serviceVariables = JsonUtils.parseJson(serviceVariablesJson, new TypeReference<>() {});
        return serviceVariables.stream()
                .map(variable -> new PlatformServiceVariable(variable.getName(), variable.getType(), variable.getDefaultValue(),
                        variable.getValue(), variable.getDescription(), variable.isSensitive()))
                .toList();
    }

    @Override
    public Collection<PlatformServiceEntryInfo> getServiceEntryInfos(final Collection<PlatformServiceEntry> serviceEntries) {
        return serviceEntries.stream()
                .map(entry -> new PlatformServiceEntryInfo(entry.getServiceName(), entry.getServiceEntryId(),
                        entry.getState(), null, entry.getServiceUrl()))
                .toList();
    }

    @Override
    public Collection<PlatformServiceDefinitionInfo> getServiceDefinitionInfos(final Collection<PlatformServiceDefinition> serviceDefinitions) {
        return serviceDefinitions.stream()
                .map(definition -> new PlatformServiceDefinitionInfo(definition.getName(), definition.getProductVersion(),
                        definition.getSupportedClouds(), definition.getCategories(), null, null))
                .toList();
    }

    @Override
    public void deactivateService(final PlatformServiceEntry serviceEntry, final String requester) {
        final Map<String, String> providerParams = serviceEntry.getDeploymentInfo().getProviderParams();
        final String privateAgentId = providerParams.get(PlatformServiceDeploymentInfo.Fields.PRIVATE_AGENT_ID);
        final PrivateAgentInfo privateAgent = agentService.findByAgentId(privateAgentId)
                .orElseThrow(() -> new ResourceNotFoundException("Private agent", privateAgentId));
        final IM3Client agentClient = agentClientFactory.syncClient(privateAgent);
        final DeactivatePlatformServiceRequest deactivateServiceRequest = DeactivatePlatformServiceRequest.builder()
                .withCloud(SdkCloud.fromValue(serviceEntry.getCloud()))
                .withRegion(serviceEntry.getRegionName())
                .withTenantName(serviceEntry.getTenantDisplayName())
                .withServiceId(providerParams.get(PlatformServiceDeploymentInfo.Fields.PRIVATE_AGENT_SERVICE_ENTRY_ID))
                .build();
        agentClient.platformServiceManager()
                .deactivate(StaticPrincipal.getPrincipal(), deactivateServiceRequest);
    }

    @Override
    public void unregisterService(final PlatformServiceDefinition serviceDefinition,
                                  final boolean serviceEntryExists) {
        throw new UnsupportedOperationException("Private agent services can be deleted only via private agent");
    }

    @Override
    public IPrivateAgentConnectionSource choosePrivateAgent(final PlatformServiceEntry serviceEntry, final Region region) {
        final Map<String, String> providerParams = serviceEntry.getDeploymentInfo().getProviderParams();
        final String privateAgentId = providerParams.get(PlatformServiceDeploymentInfo.Fields.PRIVATE_AGENT_ID);
        return agentService.findByAgentId(privateAgentId)
                .orElseThrow(() -> new ResourceNotFoundException("Private agent", privateAgentId));
    }

    @Override
    public BackupRequest buildBackupRequest(final PlatformServiceEntry serviceEntry, final String backupServer) {
        final Map<String, String> providerParams = serviceEntry.getDeploymentInfo().getProviderParams();
        return BackupRequest.builder()
                .withCloud(SdkCloud.fromValue(serviceEntry.getCloud()))
                .withRegion(serviceEntry.getRegionName())
                .withTenantName(serviceEntry.getTenantDisplayName())
                .withServiceId(providerParams.get(PlatformServiceDeploymentInfo.Fields.PRIVATE_AGENT_SERVICE_ENTRY_ID))
                .withBackupServer(backupServer)
                .build();
    }

    @Override
    public void handleCadfServiceDefinitionEvent(final CadfPrivateAgentServiceDefinitionEvent event) {
        final CadfPrivateAgentServiceAction action = event.action();
        final PlatformServiceDefinition serviceDefinitionModel = event.serviceDefinitionModel();
        switch (action) {
            case CREATE -> createServiceDefinition(serviceDefinitionModel);
            case DELETE -> deleteServiceDefinition(serviceDefinitionModel);
            case null, default ->
                    throw new IllegalArgumentException("Got unsupported private agent service definition action: " + action);
        }
    }

    private void createServiceDefinition(final PlatformServiceDefinition serviceDefinition) {
        final String serviceName = serviceDefinition.getName();
        if (definitionService.isServiceExist(serviceName)) {
            throw new IllegalStateException(String.format("Service with name '%s' already exists", serviceName));
        }

        definitionService.save(serviceDefinition);
        LOG.info("Platform service {} definition was created", serviceName);
    }

    private void deleteServiceDefinition(final PlatformServiceDefinition serviceDefinitionModel) {
        final String serviceName = serviceDefinitionModel.getName();
        final Map<String, String> providerParams = serviceDefinitionModel.getServiceDeploymentInfo().getProviderParams();
        final String privateAgentId = providerParams.get(PlatformServiceDeploymentInfo.Fields.PRIVATE_AGENT_ID);

        Optional<PlatformServiceDefinition> serviceDefinitionFromDb = definitionService.findByNameAndPrivateAgentId(serviceName, privateAgentId);
        if (serviceDefinitionFromDb.isPresent()) {
            definitionService.delete(serviceDefinitionFromDb.get());
            LOG.info("Platform service definition {} was removed", serviceName);
        } else {
            LOG.error("Platform service {} definition from private agent {} not found", serviceName, privateAgentId);
        }
    }

    @Override
    public void handleCadfServiceEntryEvent(final CadfPrivateAgentServiceEntryEvent event) {
        final CadfPrivateAgentServiceAction action = event.action();
        final String agentServiceEntryId = event.agentServiceEntryId();
        final Optional<PlatformServiceEntry> platformServiceEntry = entryService.findByAgentServiceEntryId(agentServiceEntryId);
        if (platformServiceEntry.isEmpty()) {
            LOG.warn("Platform service entry with private agent service entry id {} not found", agentServiceEntryId);
            return;
        }

        final PlatformServiceEntry serviceEntry = platformServiceEntry.get();
        switch (action) {
            case CREATE -> {
                LOG.info("Got private agent platform service entry initialization event: agent service entry id: {}; state: {}",
                        agentServiceEntryId, event.agentServiceEntryState());
                updateServiceEntryState(serviceEntry, event.agentServiceEntryState());
            }
            case DELETE -> {
                entryService.delete(serviceEntry);
                LOG.info("Platform service entry {} was deleted", serviceEntry.getServiceEntryId());
            }
            case null, default ->
                    throw new IllegalArgumentException("Got unsupported private agent service entry action: " + action);
        }
    }

    private void updateServiceEntryState(final PlatformServiceEntry serviceEntry, final String agentServiceEntryState) {
        final PlatformServiceEntryState entryState = switch (agentServiceEntryState) {
            case "CREATED" -> PlatformServiceEntryState.INITIALIZED;
            case "FAILED" -> PlatformServiceEntryState.ERROR;
            case null, default -> PlatformServiceEntryState.UNKNOWN;
        };
        entryService.updateServiceEntryState(serviceEntry, entryState);
    }

    @Override
    public PlatformServiceDeploymentType getDeploymentType() {
        return PlatformServiceDeploymentType.PRIVATE_AGENT;
    }
}
