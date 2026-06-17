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

package team.syndicate.management.extension;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.extension.SyndicateExtension;
import team.syndicate.entity.db.extension.SyndicateExtensionActionsInfo;
import team.syndicate.entity.db.extension.SyndicateExtensionApiCommandInfo;
import team.syndicate.entity.db.extension.SyndicateExtensionApiContext;
import team.syndicate.management.service.ISyndicateExtensionService;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service // todo rename + interface
public class ExtensionActionsHolder {

    private final Map<String, SyndicateExtensionActionsInfo> extensionActions = new ConcurrentHashMap<>();

    @Autowired
    public ExtensionActionsHolder(ISyndicateExtensionService extensionService) {
        extensionService.findAll()
                .forEach(this::populateWithExtensionActionsInfo);
    }

    private void populateWithExtensionActionsInfo(final SyndicateExtension extension) {
        extensionActions.put(extension.getExtensionId(), new SyndicateExtensionActionsInfo(extension));
    }

    public Optional<SyndicateExtensionApiContext> getExtensionApiContext(final String method, final String path) {
        final String apiCommandKey = SyndicateExtensionActionsInfo.getApiCommandKey(method, path);
        for (SyndicateExtensionActionsInfo info : extensionActions.values()) {
            final SyndicateExtensionApiCommandInfo commandInfo = info.getApiCommands().get(apiCommandKey);
            if (commandInfo != null) {
                return Optional.of(new SyndicateExtensionApiContext(info.getExtensionId(), commandInfo));
            }
        }
        return Optional.empty();
    }

    public Optional<String> getExtensionIdForAdminAction(final String adminActionType) {
        return extensionActions.values().stream()
                .filter(info -> info.getAdminCommands().contains(adminActionType))
                .findFirst()
                .map(SyndicateExtensionActionsInfo::getExtensionId);
    }

    public void updateExtensionActionsInfo(final SyndicateExtension extension) {
        final SyndicateExtensionActionsInfo extensionActionsInfo = extensionActions.get(extension.getExtensionId());
        if (extensionActionsInfo == null) {
            populateWithExtensionActionsInfo(extension);
        } else {
            final Map<String, SyndicateExtensionApiCommandInfo> apiCommandInfos = extension.getApiCommands().values()
                    .stream()
                    .collect(Collectors.toMap(
                            command -> SyndicateExtensionActionsInfo.getApiCommandKey(command.method(), command.path()),
                            Function.identity()));
            extensionActionsInfo.withAdminCommands(extension.getAdminCommands())
                    .withApiCommands(apiCommandInfos);
        }
    }
}