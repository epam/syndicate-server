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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.application.AddApplicationParams;
import team.syndicate.entity.application.SavedSecretData;
import team.syndicate.entity.application.ValidatedSecret;
import team.syndicate.entity.db.application.Application;
import team.syndicate.entity.db.application.ApplicationType;
import team.syndicate.management.application.IApplicationTypeStrategy;
import team.syndicate.secret.manager.IApplicationSecretManager;
import team.syndicate.utils.StringUtils;

@Component
public class DefaultApplicationStrategy implements IApplicationTypeStrategy {

    private final IApplicationSecretManager secretManager;

    @Autowired
    public DefaultApplicationStrategy(IApplicationSecretManager secretManager) {
        this.secretManager = secretManager;
    }

    @Override
    public ApplicationType supportedType() {
        return null; // not bound to any specific type — used as fallback
    }

    @Override
    public ValidatedSecret validate(final AddApplicationParams params) {
        return null;
    }

    @Override
    public SavedSecretData saveSecret(Application application, AddApplicationParams params, ValidatedSecret validatedSecret) {
        if (StringUtils.isNotBlank(params.getSecretPlaceholder())) {
            return new SavedSecretData(params.getSecretPlaceholder());
        }
        if (StringUtils.isBlank(params.getSecret())) {
            return null;
        }
        final String secretPath = secretManager.createSecret(application, params.getSecret());
        return new SavedSecretData(secretPath);
    }
}
