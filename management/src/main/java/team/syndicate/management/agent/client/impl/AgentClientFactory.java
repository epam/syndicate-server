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

package team.syndicate.management.agent.client.impl;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.RemovalListener;
import io.maestro3.sdk.M3Sdk;
import io.maestro3.sdk.M3SdkVersion;
import io.maestro3.sdk.internal.http.ClientConfiguration;
import io.maestro3.sdk.internal.provider.IM3AccessKeyProvider;
import io.maestro3.sdk.internal.provider.IM3CredentialsProvider;
import io.maestro3.sdk.internal.provider.impl.M3StaticAccessKeyProvider;
import io.maestro3.sdk.internal.provider.impl.M3StaticCredentialsProvider;
import io.maestro3.sdk.v3.client.IM3Client;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.agent.IPrivateAgentConnectionSource;
import team.syndicate.entity.db.auth.SdkKey;
import team.syndicate.entity.db.region.Region;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.exception.api.ServerException;
import team.syndicate.management.model.RabbitMqConnectionContext;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ISdkKeyService;
import team.syndicate.secret.manager.ISdkKeySecretManager;
import team.syndicate.utils.Asserts;

import java.util.concurrent.TimeUnit;

@Component
public class AgentClientFactory implements IAgentClientFactory {

    private static final Logger LOG = LoggerFactory.getLogger(AgentClientFactory.class);

    private final IRegionService regionService;
    private final ISdkKeyService sdkKeyService;
    private final ISdkKeySecretManager sdkKeySecretManager;
    private final RabbitMqConnectionContext connectionContext;

    private final Cache<CacheKey, IM3Client> clients = CacheBuilder.newBuilder()
            .expireAfterAccess(30, TimeUnit.MINUTES)
            .maximumSize(20)
            .removalListener((RemovalListener<CacheKey, IM3Client>) notification ->
                    shutdownClient(notification.getValue(), notification.getKey()))
            .build();

    private void shutdownClient(IM3Client client, CacheKey cacheKey) {
        if (client == null) {
            return;
        }

        LOG.info("Shutting down m3 client. ID: {}, async: {}", cacheKey.identifier(), cacheKey.async());
        try {
            client.close();
        } catch (Exception e) {
            LOG.error("An error occurred during m3 client shutdown. ID: {}, error: {}",
                    cacheKey.identifier(), e.getMessage(), e);
        }
    }

    @Autowired
    public AgentClientFactory(IRegionService regionService,
                              ISdkKeyService sdkKeyService,
                              ISdkKeySecretManager secretManager,
                              RabbitMqConnectionContext connectionContext) {
        this.regionService = regionService;
        this.sdkKeyService = sdkKeyService;
        this.sdkKeySecretManager = secretManager;
        this.connectionContext = connectionContext;
    }

    @Override
    public IM3Client syncClient(final IPrivateAgentConnectionSource agentConnectionSource) {
        Asserts.notNull(agentConnectionSource, "agentConnectionSource");
        return getOrCreateClient(agentConnectionSource, false);
    }

    @Override
    public IM3Client asyncClient(final IPrivateAgentConnectionSource agentConnectionSource) {
        Asserts.notNull(agentConnectionSource, "agentConnectionSource");
        return getOrCreateClient(agentConnectionSource, true);
    }

    @Override
    public IM3Client syncRegionClient(final String regionName) {
        Asserts.notBlank(regionName, "regionName");
        final Region region = regionService.findByNameOrThrowException(regionName);
        return syncClient(region);
    }

    private IM3Client getOrCreateClient(final IPrivateAgentConnectionSource agentConnectionSource,
                                        final boolean async) {
        final IPrivateAgentConnectionSource.ConnectionInfo connectionInfo = agentConnectionSource.getConnectionInfo();
        CacheKey cacheKey = new CacheKey(connectionInfo.identifier(), async);
        try {
            return clients.get(cacheKey, () -> createClient(connectionInfo, async));
        } catch (Exception e) {
            LOG.error("An error occurred during m3 client creation. Identifier: {}, error: {}",
                    cacheKey.identifier(), e.getMessage(), e);
            throw new ServerException("Failed to create m3 client for " + cacheKey.identifier);
        }
    }

    private IM3Client createClient(final IPrivateAgentConnectionSource.ConnectionInfo connectionInfo,
                                   final boolean async) {
        LOG.info("Creating new m3 client. Identifier: {}, async: {}", connectionInfo.identifier(), async);
        String agentSdkAccessKey = connectionInfo.sdkAccessKey();
        SdkKey agentSdkKey = sdkKeyService.findByAccessKey(agentSdkAccessKey)
                .orElseThrow(() -> new ServerException("Invalid SDK key provided"));
        char[] secret = sdkKeySecretManager.getSecret(agentSdkKey.getSecretKey())
                .orElseThrow(() -> new ServerException("Failed to retrieve SDK key secret"));

        IM3CredentialsProvider credentialsProvider = new M3StaticCredentialsProvider(agentSdkAccessKey, new String(secret));
        IM3AccessKeyProvider accessKeyProvider = new M3StaticAccessKeyProvider(agentSdkAccessKey);
        return M3Sdk.clientBuilder()
                .async(async)
                .withVersion(M3SdkVersion.V3)
                .withAccessKeyProvider(accessKeyProvider)
                .withCredentialsProvider(credentialsProvider)
                .withRabbitExecutor()
                .sslEnabled(connectionContext.sslEnabled())
                .withVirtualHost(connectionContext.virtualHost())
                .withHost(connectionContext.host())
                .withPort(connectionContext.port())
                .withUsername(connectionContext.username())
                .withPassword(connectionContext.password())
                .withSyncRequestQueueName(connectionInfo.syncRequestQueue())
                .withAsyncRequestQueueName(connectionInfo.asyncRequestQueue())
                .withRequestExchangeName(connectionInfo.exchangeName())
                .withResponseQueue(connectionInfo.responseQueue())
                .withTimeoutMillis(ClientConfiguration.DEFAULT_RABBIT_CONNECTION_TIMEOUT_MILLIS * 2)
                .build();
    }

    private record CacheKey(String identifier, boolean async) {
    }
}
