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

package team.syndicate.management.application.impl;

import com.azure.core.credential.AccessToken;
import com.azure.core.credential.TokenRequestContext;
import com.azure.identity.ClientCertificateCredential;
import com.azure.identity.ClientCertificateCredentialBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.application.AddApplicationParams;
import team.syndicate.entity.application.AzureCertificateSecretDto;
import team.syndicate.entity.application.SavedSecretData;
import team.syndicate.entity.application.ValidatedSecret;
import team.syndicate.entity.db.application.Application;
import team.syndicate.entity.db.application.ApplicationType;
import team.syndicate.management.application.IApplicationTypeStrategy;
import team.syndicate.management.exception.api.ServerException;
import team.syndicate.secret.manager.IAzureCertificateSecretManager;
import team.syndicate.utils.JsonUtils;
import team.syndicate.utils.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;

@Component
public class AzureCertificateApplicationStrategy implements IApplicationTypeStrategy {

    private final DefaultApplicationStrategy defaultApplicationStrategy;
    private final IAzureCertificateSecretManager certificateSecretManager;

    @Autowired
    public AzureCertificateApplicationStrategy(DefaultApplicationStrategy defaultApplicationStrategy,
                                               IAzureCertificateSecretManager certificateSecretManager) {
        this.defaultApplicationStrategy = defaultApplicationStrategy;
        this.certificateSecretManager = certificateSecretManager;
    }

    @Override
    public ApplicationType supportedType() {
        return ApplicationType.AZURE_CERTIFICATE;
    }

    @Override
    public ValidatedSecret validate(final AddApplicationParams params) {
        final String secret = params.getSecret();
        final AzureCertificateSecretDto azureCertificateSecret = JsonUtils.parseJson(secret, AzureCertificateSecretDto.class);
        final byte[] certBytes = Base64.getDecoder().decode(azureCertificateSecret.getCertificateBase64());
        try (final InputStream certStream = new ByteArrayInputStream(certBytes)) {
            final ClientCertificateCredential credential = new ClientCertificateCredentialBuilder()
                    .tenantId(String.valueOf(params.getMeta().get(Application.Fields.Meta.TENANT_ID)))
                    .clientId(String.valueOf(params.getMeta().get(Application.Fields.Meta.CLIENT_ID)))
                    .pfxCertificate(certStream)
                    .clientCertificatePassword(azureCertificateSecret.getCertificatePassword())
                    .build();
            final TokenRequestContext requestContext = new TokenRequestContext()
                    .addScopes("https://management.azure.com/.default");
            final AccessToken token = credential.getTokenSync(requestContext);
            if (token == null || StringUtils.isBlank(token.getToken())) {
                throw new RuntimeException("Failed to acquire token with provided certificate");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return new AzureCertificateValidatedSecret(azureCertificateSecret, certBytes);
    }

    @Override
    public SavedSecretData saveSecret(final Application application,
                                      final AddApplicationParams params,
                                      final ValidatedSecret validatedSecret) {
        final SavedSecretData savedSecretData = defaultApplicationStrategy.saveSecret(application, params, validatedSecret);

        final AzureCertificateValidatedSecret validated = (AzureCertificateValidatedSecret) validatedSecret;
        try {
            final IAzureCertificateSecretManager.AzureTransitKeyInfo azureTransitKeyInfo =
                    certificateSecretManager.importTransitKey(
                            application,
                            validated.dto.getCertificateBase64(),
                            validated.dto.getCertificatePassword());
            savedSecretData.withMeta(Application.Fields.Meta.CERTIFICATE_THUMBPRINT, azureTransitKeyInfo.certThumbprint())
                    .withMeta(Application.Fields.Meta.VAULT_TRANSIT_KEY_NAME, azureTransitKeyInfo.keyName());
        } catch (Exception e) {
            throw new ServerException("Failed to import certificate to transit vault", e);
        }

        return savedSecretData;
    }

    public record AzureCertificateValidatedSecret(AzureCertificateSecretDto dto, byte[] certBytes)
            implements ValidatedSecret {}
}
