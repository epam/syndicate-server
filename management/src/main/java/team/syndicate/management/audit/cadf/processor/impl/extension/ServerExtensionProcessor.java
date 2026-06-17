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

package team.syndicate.management.audit.cadf.processor.impl.extension;

import io.maestro3.cadf.converter.ICadfConverter;
import io.maestro3.cadf.model.CadfAuditEvent;
import io.maestro3.cadf.model.CadfResourceTypes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.extension.SyndicateExtension;
import team.syndicate.management.audit.cadf.processor.ICadfEventProcessor;
import team.syndicate.management.extension.ExtensionActionsHolder;
import team.syndicate.management.service.ISyndicateExtensionService;

import java.util.Optional;

@Component
public class ServerExtensionProcessor implements ICadfEventProcessor {

    private final ICadfConverter<SyndicateExtension> cadfConverter;
    private final ISyndicateExtensionService syndicateExtensionService;
    private final ExtensionActionsHolder extensionActionsHolder;

    @Autowired
    public ServerExtensionProcessor(ICadfConverter<SyndicateExtension> cadfConverter,
                                    ISyndicateExtensionService syndicateExtensionService,
                                    ExtensionActionsHolder extensionActionsHolder) {
        this.cadfConverter = cadfConverter;
        this.syndicateExtensionService = syndicateExtensionService;
        this.extensionActionsHolder = extensionActionsHolder;
    }

    @Override
    public String getEventGroup() {
        return CadfResourceTypes.privateAgent().getRelativeUri();
    }

    @Override
    public String getTargetType() {
        return "server_extension";
    }

    @Override
    public void processEvent(CadfAuditEvent cadfEvent) {
        final SyndicateExtension syndicateExtension = cadfConverter.unconvert(cadfEvent);
        final String extensionId = syndicateExtension.getExtensionId();
        final Optional<SyndicateExtension> extensionFromDb = syndicateExtensionService.findById(extensionId);
        if (extensionFromDb.isEmpty()) {
            syndicateExtensionService.save(syndicateExtension);
        } else {
            syndicateExtensionService.update(extensionFromDb.get(), syndicateExtension);
        }

        extensionActionsHolder.updateExtensionActionsInfo(syndicateExtension);
    }
}
