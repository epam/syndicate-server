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

package team.syndicate.management.ssh_key.internal.impl;

import io.maestro3.sdk.v3.client.IM3Client;
import io.maestro3.sdk.v3.core.M3Result;
import io.maestro3.sdk.v3.core.ResultStatus;
import io.maestro3.sdk.v3.core.StaticPrincipal;
import io.maestro3.sdk.v3.model.SdkCloud;
import io.maestro3.sdk.v3.model.instance.SdkKeyPair;
import io.maestro3.sdk.v3.request.ssh.AddKeyRequest;
import io.maestro3.sdk.v3.request.ssh.DeleteKeyRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.ssh_key.SshKey;
import team.syndicate.entity.db.ssh_key.SshKeySpread;
import team.syndicate.entity.db.ssh_key.SshKeySpreadStatus;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.agent.response.AgentResponseHandler;
import team.syndicate.management.constant.ExecutorConstants;
import team.syndicate.management.service.ISshKeyService;
import team.syndicate.management.ssh_key.internal.ISshKeySpreadManagementService;
import team.syndicate.utils.CollectionUtils;

import java.util.Collection;

@Service
public class SshKeySpreadManagementService implements ISshKeySpreadManagementService {

    private static final Logger LOG = LoggerFactory.getLogger(SshKeySpreadManagementService.class);

    private final ISshKeyService sshKeyService;
    private final IAgentClientFactory agentClientFactory;

    public SshKeySpreadManagementService(ISshKeyService sshKeyService,
                                         IAgentClientFactory agentClientFactory) {
        this.sshKeyService = sshKeyService;
        this.agentClientFactory = agentClientFactory;
    }

    @Override
    @Async(ExecutorConstants.SSH_KEY_THREAD_TASK_EXECUTOR)
    public void handleSshKeyCreationAsync(final SshKey sshKey) {
        MDC.put("SSH key ID", sshKey.getId());
        MDC.put("action", "CREATE_SPREADS");
        try {
            final Collection<SshKeySpread> spreadsToCreate = sshKey.getSpreads().stream()
                    .filter(spread -> SshKeySpreadStatus.PENDING_CREATION.equals(spread.getStatus()))
                    .toList();
            if (CollectionUtils.isEmpty(spreadsToCreate)) {
                LOG.info("There are no spreads to create");
                return;
            }

            LOG.info("There are {} spreads to create", spreadsToCreate.size());
            spreadsToCreate.forEach(spread -> createSshKey(spread, sshKey.getName(), sshKey.getPublicPart()));
            sshKeyService.save(sshKey);
            LOG.info("Spreads creation is complete");
        } finally {
            MDC.clear();
        }
    }

    @Override
    @Async(ExecutorConstants.SSH_KEY_THREAD_TASK_EXECUTOR)
    public void handleSshKeyDeletionAsync(final SshKey sshKey,
                                          final Collection<SshKeySpread> spreadsToDelete) {
        MDC.put("SSH key ID", sshKey.getId());
        MDC.put("action", "REMOVE_SPREADS");
        try {
            if (CollectionUtils.isEmpty(spreadsToDelete)) {
                return;
            }

            LOG.info("There are {} spreads to remove", spreadsToDelete.size());
            spreadsToDelete.stream()
                    .filter(spread -> spread.getStatus() != SshKeySpreadStatus.FAILED)
                    .forEach(spread -> deleteSshKey(spread, sshKey.getName()));
            LOG.info("Spreads removal is complete");
        } finally {
            MDC.clear();
        }
    }

    private void createSshKey(final SshKeySpread keySpread, final String keyName, final String publicPart) {
        final AddKeyRequest request = AddKeyRequest.builder()
                .withName(keyName)
                .withPublicKey(publicPart)
                .withCloud(SdkCloud.fromValue(keySpread.getCloud()))
                .withTenantName(keySpread.getTenantDisplayName())
                .withRegion(keySpread.getRegionName())
                .build();

        try {
            final IM3Client agentClient = agentClientFactory.syncRegionClient(keySpread.getRegionName());
            final M3Result<SdkKeyPair> result = agentClient.resourceManager().addKey(StaticPrincipal.getPrincipal(), request);
            final SshKeySpreadStatus sshKeySpreadStatus = resolveSpreadStatus(result);
            final String statusMessage = sshKeySpreadStatus == SshKeySpreadStatus.FAILED ? result.getReadableError() : null;
            keySpread.withStatus(sshKeySpreadStatus)
                    .withStatusMessage(statusMessage);
        } catch (Exception e) {
            LOG.error("Failed to create SSH key {}. Reason: {}", keyName, e.getMessage());
            keySpread.withStatus(SshKeySpreadStatus.FAILED)
                    .withStatusMessage(e.getMessage());
        }
    }

    private void deleteSshKey(final SshKeySpread keySpread, final String keyName) {
        final String regionName = keySpread.getRegionName();
        final DeleteKeyRequest request = DeleteKeyRequest.builder()
                .withName(keyName)
                .withTenantName(keySpread.getTenantDisplayName())
                .withRegion(regionName)
                .build();

        try {
            final IM3Client agentClient = agentClientFactory.syncRegionClient(regionName);
            M3Result<Void> result = agentClient.resourceManager().deleteKey(StaticPrincipal.getPrincipal(), request);
            AgentResponseHandler.handleAgentResponseSilently(result);
        } catch (Exception e) {
            LOG.error("Failed to delete SSH key {}, tenant {}, region {}. Reason: {}",
                    keyName, keySpread.getTenantName(), regionName, e.getMessage());
        }
    }

    private SshKeySpreadStatus resolveSpreadStatus(final M3Result<?> agentResponse) {
        final ResultStatus status = agentResponse.getStatus();
        if (status == ResultStatus.SUCCESS) {
            return SshKeySpreadStatus.AVAILABLE;
        }
        return SshKeySpreadStatus.FAILED;
    }
}
