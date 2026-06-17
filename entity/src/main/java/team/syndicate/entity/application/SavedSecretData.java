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

package team.syndicate.entity.application;

import java.util.HashMap;
import java.util.Map;

public class SavedSecretData {

    private final String secretPath;
    private final Map<String, Object> secretMeta = HashMap.newHashMap(2);

    public SavedSecretData(String secretPath) {
        this.secretPath = secretPath;
    }

    public SavedSecretData withMeta(String key, Object value) {
        secretMeta.put(key, value);
        return this;
    }

    public String getSecretPath() {
        return secretPath;
    }

    public Map<String, Object> getSecretMeta() {
        return secretMeta;
    }
}
