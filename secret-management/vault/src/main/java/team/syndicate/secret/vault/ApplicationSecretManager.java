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

package team.syndicate.secret.vault;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.vault.core.VaultTemplate;
import team.syndicate.entity.db.application.Application;
import team.syndicate.secret.manager.IApplicationSecretManager;
import team.syndicate.utils.JsonUtils;

import java.util.Optional;

@Service
public class ApplicationSecretManager extends BaseSecretManager<ApplicationSecretManager.ApplicationSecret> implements IApplicationSecretManager {

    private static final String APP_SECRET_IDENTIFIER_PATTERN = "app.%s";

    @Autowired
    public ApplicationSecretManager(@Value("${vault.kv.engine.path}") String secretEnginePath,
                                    VaultTemplate vaultTemplate,
                                    @Value("${vault.application.secret.folder:application}") String folder) {
        super(ApplicationSecret.class, secretEnginePath, vaultTemplate, folder);
    }

    @Override
    public String createSecret(final Application application, final String secret) {
        return super.create(getIdentifier(application), new ApplicationSecret(secret));
    }

    @Override
    public <C> Optional<C> getSecret(final Application application, final Class<C> responseClass) {
        return super.get(getIdentifier(application))
                .map(ApplicationSecret::getSecret)
                .map(json -> JsonUtils.parseJson(json, responseClass));
    }

    private String getIdentifier(final Application application) {
        return String.format(APP_SECRET_IDENTIFIER_PATTERN, application.getApplicationId());
    }

    static class ApplicationSecret {
        private String secret;

        // for deserializing
        ApplicationSecret() {}

        ApplicationSecret(String secret) {
            this.secret = secret;
        }

        public String getSecret() {
            return secret;
        }
    }
}
