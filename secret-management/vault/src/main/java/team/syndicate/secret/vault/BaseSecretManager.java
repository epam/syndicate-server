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

import org.springframework.vault.core.VaultTemplate;
import org.springframework.vault.core.VaultVersionedKeyValueOperations;
import org.springframework.vault.support.Versioned;

import java.util.Optional;

public abstract class BaseSecretManager<R> {

    private final Class<R> responseClass;
    private final VaultVersionedKeyValueOperations operations;
    private final String folder;

    protected BaseSecretManager(Class<R> responseClass, String secretEnginePath, VaultTemplate vaultTemplate) {
        this.responseClass = responseClass;
        this.operations = vaultTemplate.opsForVersionedKeyValue(secretEnginePath);
        this.folder = null;
    }

    protected BaseSecretManager(Class<R> responseClass, String secretEnginePath, VaultTemplate vaultTemplate,
                                String folder) {
        this.responseClass = responseClass;
        this.operations = vaultTemplate.opsForVersionedKeyValue(secretEnginePath);
        this.folder = folder;
    }

    protected String create(String identifier, R secret) {
        String path = buildSecretPath(identifier);
        operations.put(path, secret);
        return path;
    }

    protected Optional<R> get(String identifier) {
        String path = buildSecretPath(identifier);
        Versioned<R> response = operations.get(path, responseClass);
        return Optional.ofNullable(response)
                .map(Versioned::getData);
    }

    protected void delete(String identifier) {
        String path = buildSecretPath(identifier);
        operations.opsForKeyValueMetadata().delete(path);
    }

    private String buildSecretPath(String identifier) {
        return Optional.ofNullable(folder).map(s -> String.join("/", s, identifier)).orElse(identifier);
    }
}
