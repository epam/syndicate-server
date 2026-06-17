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

package team.syndicate.management.paas.deployment;

import io.maestro3.sdk.v3.request.backup.BackupRequest;
import team.syndicate.entity.agent.IPrivateAgentConnectionSource;
import team.syndicate.entity.db.paas.PlatformServiceDefinition;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentInfo;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentType;
import team.syndicate.entity.db.paas.PlatformServiceEntry;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.paas.PlatformServiceDefinitionInfo;
import team.syndicate.entity.paas.PlatformServiceEntryInfo;
import team.syndicate.management.model.paas.PlatformServiceVariable;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;

import java.util.Collection;
import java.util.Map;

public interface IPlatformServiceDeploymentManager {

    PlatformServiceDeploymentInfo handleServiceRegistration(String serviceName, Map<String, String> deploymentParams);

    String buildRegistrationMessage(PlatformServiceDefinition platformServiceDefinition);

    PlatformServiceEntry activateService(Tenant tenant, Region region,
                                         Map<String, String> providerParams,
                                         Map<String, TerraformUserVariable> userVariables,
                                         String requester, String serviceName);

    PlatformServiceEntryInfo convertEntryInfo(PlatformServiceEntry platformServiceEntry);

    Collection<PlatformServiceVariable> getServiceVariables(Map<String, String> providerParams);

    Collection<PlatformServiceEntryInfo> getServiceEntryInfos(Collection<PlatformServiceEntry> serviceEntries);

    Collection<PlatformServiceDefinitionInfo> getServiceDefinitionInfos(Collection<PlatformServiceDefinition> serviceDefinitions);

    void deactivateService(PlatformServiceEntry serviceEntry, String requester);

    void unregisterService(PlatformServiceDefinition serviceDefinition, boolean serviceEntryExists);

    IPrivateAgentConnectionSource choosePrivateAgent(PlatformServiceEntry serviceEntry, Region region);

    BackupRequest buildBackupRequest(PlatformServiceEntry entry, String backupServer);

    PlatformServiceDeploymentType getDeploymentType();
}
