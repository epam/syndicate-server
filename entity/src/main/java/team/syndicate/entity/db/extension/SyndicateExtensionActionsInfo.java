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

package team.syndicate.entity.db.extension;

import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class SyndicateExtensionActionsInfo {
    private final String extensionId;
    private Collection<String> adminCommands;
    private Map<String, SyndicateExtensionApiCommandInfo> apiCommands;

    public SyndicateExtensionActionsInfo(SyndicateExtension extension) {
        this.extensionId = extension.getExtensionId();
        this.adminCommands = extension.getAdminCommands();
        this.apiCommands = extension.getApiCommands()
                .values()
                .stream()
                .collect(Collectors.toMap(
                        apiCommandInfo -> getApiCommandKey(apiCommandInfo.method(), apiCommandInfo.path()), Function.identity()));
    }

    public String getExtensionId() {
        return extensionId;
    }

    public Collection<String> getAdminCommands() {
        return adminCommands;
    }

    public SyndicateExtensionActionsInfo withAdminCommands(Collection<String> adminCommands) {
        this.adminCommands = adminCommands;
        return this;
    }

    public Map<String, SyndicateExtensionApiCommandInfo> getApiCommands() {
        return apiCommands;
    }

    public SyndicateExtensionActionsInfo withApiCommands(Map<String, SyndicateExtensionApiCommandInfo> apiCommands) {
        this.apiCommands = apiCommands;
        return this;
    }

    public static String getApiCommandKey(final String method, final String path) {
        return method + "::" + path;
    }
}
