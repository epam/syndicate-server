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

package team.syndicate.management.audit.cadf.converter;

import io.maestro3.cadf.converter.ICadfConverter;
import io.maestro3.cadf.model.CadfAttachment;
import io.maestro3.cadf.model.CadfAuditEvent;
import io.maestro3.sdk.v3.model.terraform.template.SdkTerraformTemplateVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.cadf.CadfPrivateAgentServiceAction;
import team.syndicate.entity.cadf.CadfPrivateAgentServiceDefinitionEvent;
import team.syndicate.entity.db.paas.PlatformServiceDefinition;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentInfo;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentType;
import team.syndicate.management.service.IPrivateAgentService;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.JsonUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Component
public class CadfEventPrivateAgentServiceDefinitionConverter extends AbstractCadfConverter
        implements ICadfConverter<CadfPrivateAgentServiceDefinitionEvent> {

    private final IPrivateAgentService privateAgentService;

    @Autowired
    public CadfEventPrivateAgentServiceDefinitionConverter(IPrivateAgentService privateAgentService) {
        this.privateAgentService = privateAgentService;
    }

    @Override
    public CadfAuditEvent convert(final CadfPrivateAgentServiceDefinitionEvent serviceDefinition) {
        throw new UnsupportedOperationException();
    }

    @Override
    public CadfPrivateAgentServiceDefinitionEvent unconvert(final CadfAuditEvent cadfAuditEvent) {
        final CadfPrivateAgentServiceAction action = CadfPrivateAgentServiceAction
                .valueOf(cadfAuditEvent.getAction().toUpperCase());
        final String serviceName = extractAttachmentContent(cadfAuditEvent, "name");
        final String tenantDisplayName = extractAttachmentContent(cadfAuditEvent, "tenant");
        final String cloud = extractAttachmentContent(cadfAuditEvent, "cloud");
        final String description = extractAttachmentContent(cadfAuditEvent, "description");
        final String privateAgentName = extractPrivateAgentName(cadfAuditEvent);

        final boolean agentExist = privateAgentService.isAgentExist(privateAgentName);
        if (!agentExist) {
            throw new IllegalStateException("Got event from unknown private agent: " + privateAgentName);
        }

        final PlatformServiceDeploymentInfo deploymentInfo = buildDeploymentInfo(privateAgentName, cadfAuditEvent);
        final PlatformServiceDefinition serviceDefinition = new PlatformServiceDefinition()
                .withName(serviceName)
                .withTitle(serviceName)
                .withSupportedClouds(Collections.singleton(cloud))
                .withTenantDisplayName(tenantDisplayName)
                .withDescription(description)
                .withServiceDeploymentInfo(deploymentInfo);
        return new CadfPrivateAgentServiceDefinitionEvent(action, serviceDefinition);
    }

    private PlatformServiceDeploymentInfo buildDeploymentInfo(final String privateAgentName, final CadfAuditEvent cadfAuditEvent) {
        final Map<String, String> providerParams = HashMap.newHashMap(2);
        providerParams.put(PlatformServiceDeploymentInfo.Fields.PRIVATE_AGENT_ID, privateAgentName);
        final PlatformServiceDeploymentInfo deploymentInfo = new PlatformServiceDeploymentInfo()
                .withProviderType(PlatformServiceDeploymentType.PRIVATE_AGENT)
                .withProviderParams(providerParams);


        final CadfAttachment<Map<String, SdkTerraformTemplateVariable>> variables = extractAttachment(cadfAuditEvent, "variables");
        if (variables != null && CollectionUtils.isNotEmpty(variables.getContent())) {
            final String variablesJson = JsonUtils.convertToJson(variables.getContent().values());
            providerParams.put(PlatformServiceDeploymentInfo.Fields.SERVICE_VARIABLES, variablesJson);
        }

        return deploymentInfo;
    }
}
