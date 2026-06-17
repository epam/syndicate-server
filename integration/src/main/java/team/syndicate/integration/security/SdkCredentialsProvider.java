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

package team.syndicate.integration.security;

import io.maestro3.sdk.internal.provider.IM3CredentialsProvider;
import io.maestro3.sdk.v3.core.M3Credentials;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.auth.SdkKey;
import team.syndicate.management.exception.api.AuthException;
import team.syndicate.management.service.ISdkKeyService;
import team.syndicate.secret.manager.ISdkKeySecretManager;

import java.util.Optional;

@Service
public class SdkCredentialsProvider implements IM3CredentialsProvider {

    private static final Logger LOG = LoggerFactory.getLogger(SdkCredentialsProvider.class);

    private final ISdkKeyService sdkKeyService;
    private final ISdkKeySecretManager secretManager;

    @Autowired
    public SdkCredentialsProvider(ISdkKeyService sdkKeyService,
                                  ISdkKeySecretManager secretManager) {
        this.sdkKeyService = sdkKeyService;
        this.secretManager = secretManager;
    }

    @Override
    public M3Credentials getCredentials(String accessKey) {
        LOG.debug("[AUTH] Resolving credentials for accessKey: {}", accessKey);
        final Optional<SdkKey> sdkKeyOptional = sdkKeyService.findByAccessKey(accessKey);
        if (sdkKeyOptional.isEmpty()) {
            LOG.warn("[AUTH] SdkKey not found or expired for accessKey: {}", accessKey);
            throw new AuthException(String.format("Authorization failed. Access Key: %s", accessKey));
        }
        final SdkKey sdkKey = sdkKeyOptional.get();
        LOG.debug("[AUTH] SdkKey found. AccessKey: {}, principal: {}, expiration: {}", accessKey, sdkKey.getPrincipal(), sdkKey.getExpiration());

        final Optional<char[]> secretOptional = secretManager.getSecret(sdkKey.getSecretKey());
        if (secretOptional.isEmpty()) {
            LOG.warn("[AUTH] Secret not found in Vault for accessKey: {}, secretKeyRef: {}", accessKey, sdkKey.getSecretKey());
            throw new AuthException(String.format("Authorization failed. Access Key: %s", accessKey));
        }
        LOG.debug("[AUTH] Secret resolved from Vault for accessKey: {}", accessKey);
        return new M3Credentials(accessKey, new String(secretOptional.get()));
    }
}
