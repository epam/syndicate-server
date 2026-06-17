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
import team.syndicate.secret.manager.ISdkKeySecretManager;

import java.util.Optional;

@Service
public class SdkKeySecretManager extends BaseSecretManager<SdkKeySecretManager.SdkKeySecret> implements ISdkKeySecretManager {

    @Autowired
    public SdkKeySecretManager(@Value("${vault.kv.engine.path}") String secretEnginePath,
                               VaultTemplate vaultTemplate) {
        super(SdkKeySecret.class, secretEnginePath, vaultTemplate);
    }

    @Override
    public Optional<char[]> getSecret(String identifier) {
        return super.get(identifier)
                .map(SdkKeySecret::getData);
    }

    public static final class SdkKeySecret {
        private char[] data;

        public char[] getData() {
            return data;
        }
    }
}
