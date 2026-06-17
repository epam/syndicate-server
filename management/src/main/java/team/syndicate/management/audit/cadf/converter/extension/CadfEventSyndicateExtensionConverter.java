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

package team.syndicate.management.audit.cadf.converter.extension;

import com.fasterxml.jackson.core.type.TypeReference;
import io.maestro3.cadf.converter.ICadfConverter;
import io.maestro3.cadf.model.CadfAuditEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.extension.SyndicateExtension;
import team.syndicate.entity.db.extension.SyndicateExtensionApiCommandInfo;
import team.syndicate.entity.db.extension.SyndicateExtensionTerraformSenderConfig;
import team.syndicate.management.audit.cadf.converter.AbstractCadfConverter;
import team.syndicate.management.service.ISdkKeyService;
import team.syndicate.utils.JsonUtils;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class CadfEventSyndicateExtensionConverter extends AbstractCadfConverter implements ICadfConverter<SyndicateExtension> {

    private final ISdkKeyService sdkKeyService;

    @Autowired
    public CadfEventSyndicateExtensionConverter(ISdkKeyService sdkKeyService) {
        this.sdkKeyService = sdkKeyService;
    }

    @Override
    public CadfAuditEvent convert(SyndicateExtension extension) {
        throw new UnsupportedOperationException();
    }

    @Override
    public SyndicateExtension unconvert(CadfAuditEvent cadfEvent) {
        String extensionName = extractAttachmentContent(cadfEvent, "extensionId");
        String syncQueue = extractAttachmentContent(cadfEvent, "syncQueue");
        String asyncQueue = extractAttachmentContent(cadfEvent, "asyncQueue");
        String responseQueue = extractAttachmentContent(cadfEvent, "responseQueue");
        String exchange = extractAttachmentContent(cadfEvent, "exchange");
        String sdkKey = extractAttachmentContent(cadfEvent, "sdkKey");
        validateKey(sdkKey);
        String adminCommands = extractAttachmentContent(cadfEvent, "adminCommands");
        List<String> adminCommandTypes = JsonUtils.parseJson(adminCommands, new TypeReference<>() {});
        String terraformSenderConfigJson = extractAttachmentContent(cadfEvent, "terraformSenderConfig");
        SyndicateExtensionTerraformSenderConfig terraformSenderConfig = JsonUtils.parseJson(terraformSenderConfigJson,
                SyndicateExtensionTerraformSenderConfig.class);
        String apiCommandsJson = extractAttachmentContent(cadfEvent, "apiCommands");
        List<SyndicateExtensionApiCommandInfo> apiCommands = JsonUtils.parseJson(apiCommandsJson, new TypeReference<>() {});

        return new SyndicateExtension()
                .withExtensionId(extensionName)
                .withName(extensionName)
                .withSyncQueue(syncQueue)
                .withAsyncQueue(asyncQueue)
                .withResponseQueue(responseQueue)
                .withExchangeName(exchange)
                .withSdkKey(sdkKey)
                .withAdminCommands(adminCommandTypes)
                .withTerraformSenderConfig(terraformSenderConfig)
                .withApiCommands(apiCommands.stream()
                        .collect(Collectors.toMap(SyndicateExtensionApiCommandInfo::actionType, Function.identity())));
    }

    private void validateKey(String sdkKey) {
        boolean keyExist = sdkKeyService.isKeyExist(sdkKey);
        if (!keyExist) {
            throw new IllegalStateException("Wrong SDK key provided. Access key: " + sdkKey);
        }
    }
}
