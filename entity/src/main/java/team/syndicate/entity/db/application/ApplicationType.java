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

package team.syndicate.entity.db.application;

import team.syndicate.entity.application.AddApplicationParams;
import team.syndicate.entity.application.AzureCertificateSecretDto;
import team.syndicate.utils.Asserts;
import team.syndicate.utils.JsonUtils;
import team.syndicate.utils.StringUtils;

import java.util.Map;
import java.util.stream.Stream;

public enum ApplicationType {
    AWS_ROLE(false) {
        @Override
        public void validateSecretSpecified(final AddApplicationParams params) {
            final Map<String, Object> meta = params.getMeta();
            Asserts.notNull(meta.get(Application.Fields.Meta.ACCOUNT_NUMBER), "meta.accountNumber must be specified");
            Asserts.notNull(meta.get(Application.Fields.Meta.ROLE_NAME), "meta.roleName must be specified");
        }
    },
    AWS_INSTANCE_PROFILE {
        @Override
        public void validateSecretSpecified(final AddApplicationParams params) {
            // do nothing
        }
    },
    AWS_CREDENTIALS,
    AZURE_CERTIFICATE {
        @Override
        public void validateSecretSpecified(final AddApplicationParams params) {
            final Map<String, Object> meta = params.getMeta();
            Asserts.notNull(meta.get(Application.Fields.Meta.TENANT_ID), "meta.tenantId must be specified");
            Asserts.notNull(meta.get(Application.Fields.Meta.CLIENT_ID), "meta.clientId must be specified");
            final String secret = params.getSecret();
            Asserts.notBlank(secret, "secret must be specified");
            final AzureCertificateSecretDto azureCertificateSecret = JsonUtils.parseJson(secret, AzureCertificateSecretDto.class);
            Asserts.notNull(azureCertificateSecret.getCertificateBase64(), "secret.certificate_base64 must be specified");
            Asserts.notNull(azureCertificateSecret.getCertificatePassword(), "secret.certificate_password must be specified");
        }
    };

    private final boolean independent;

    ApplicationType(boolean independent) {
        this.independent = independent;
    }

    ApplicationType() {
        this.independent = true;
    }

    public boolean isIndependent() {
        return independent;
    }

    public void validateSecretSpecified(final AddApplicationParams params) {
        if (StringUtils.isBlank(params.getSecret()) == StringUtils.isBlank(params.getSecretPlaceholder())) {
            throw new IllegalArgumentException("One of parameters must be specified: secret or secret placeholder");
        }
    }

    public static ApplicationType fromString(final String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }

        return Stream.of(values())
                .filter(type -> type.name().equalsIgnoreCase(value))
                .findFirst()
                .orElse(null);
    }
}
