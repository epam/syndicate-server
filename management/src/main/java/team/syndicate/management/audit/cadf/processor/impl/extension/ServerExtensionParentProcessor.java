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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.cadf.extension.CadfExtensionParentData;
import team.syndicate.management.audit.cadf.processor.ICadfEventProcessor;
import team.syndicate.management.service.IParentService;

@Component
public class ServerExtensionParentProcessor implements ICadfEventProcessor {

    private static final Logger LOG = LoggerFactory.getLogger(ServerExtensionParentProcessor.class);

    private final IParentService parentService;
    private final ICadfConverter<CadfExtensionParentData> cadfConverter;

    @Autowired
    public ServerExtensionParentProcessor(IParentService parentService, ICadfConverter<CadfExtensionParentData> cadfConverter) {
        this.parentService = parentService;
        this.cadfConverter = cadfConverter;
    }

    @Override
    public String getEventGroup() {
        return CadfResourceTypes.privateAgent().getRelativeUri();
    }

    @Override
    public String getTargetType() {
        return "server_extension_parent";
    }

    @Override
    public void processEvent(CadfAuditEvent cadfEvent) {
        final CadfExtensionParentData parentData = cadfConverter.unconvert(cadfEvent);
        final String action = cadfEvent.getAction();
        if (action.equals("create")) {
            parentService.save(parentData.getParent());
        } else {
            LOG.error("Unsupported extension parent action: {}", action);
        }
    }
}
