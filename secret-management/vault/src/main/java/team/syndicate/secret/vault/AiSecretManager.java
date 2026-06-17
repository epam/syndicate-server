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
import team.syndicate.secret.manager.IAiKeySecretManager;

import java.util.Optional;

@Service
public class AiSecretManager extends BaseSecretManager<AiSecretManager.AiSecret> implements IAiKeySecretManager {
    private static final String AI_SECRET_IDENTIFIER_PATTERN = "ai.%s";

    @Autowired
    public AiSecretManager(@Value("${vault.kv.engine.path}") String secretEnginePath,
                           VaultTemplate vaultTemplate) {
        super(AiSecret.class, secretEnginePath, vaultTemplate);
    }

    @Override
    public Optional<String> getSecret(String identifier) {
        return super.get(AI_SECRET_IDENTIFIER_PATTERN.formatted(identifier))
                .map(AiSecret::getData);
    }

    public static final class AiSecret {
        private String data;

        public String getData() {
            return data;
        }
    }
}
