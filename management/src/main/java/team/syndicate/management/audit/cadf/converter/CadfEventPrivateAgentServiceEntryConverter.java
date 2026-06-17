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

package team.syndicate.management.audit.cadf.converter;

import io.maestro3.cadf.converter.ICadfConverter;
import io.maestro3.cadf.model.CadfAuditEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.cadf.CadfPrivateAgentServiceAction;
import team.syndicate.entity.cadf.CadfPrivateAgentServiceEntryEvent;
import team.syndicate.management.service.IPrivateAgentService;

@Component
public class CadfEventPrivateAgentServiceEntryConverter extends AbstractCadfConverter
        implements ICadfConverter<CadfPrivateAgentServiceEntryEvent> {

    private final IPrivateAgentService privateAgentService;

    @Autowired
    public CadfEventPrivateAgentServiceEntryConverter(IPrivateAgentService privateAgentService) {
        this.privateAgentService = privateAgentService;
    }

    @Override
    public CadfAuditEvent convert(CadfPrivateAgentServiceEntryEvent cadfPrivateAgentServiceEntryEvent) {
        throw new UnsupportedOperationException();
    }

    @Override
    public CadfPrivateAgentServiceEntryEvent unconvert(CadfAuditEvent cadfAuditEvent) {
        final CadfPrivateAgentServiceAction action = team.syndicate.entity.cadf.CadfPrivateAgentServiceAction
                .valueOf(cadfAuditEvent.getAction().toUpperCase());
        final String agentServiceEntryId = extractAttachmentContent(cadfAuditEvent, "id");
        final String agentServiceEntryState = extractAttachmentContent(cadfAuditEvent, "state");
        final String privateAgentName = extractPrivateAgentName(cadfAuditEvent);

        final boolean agentExist = privateAgentService.isAgentExist(privateAgentName);
        if (!agentExist) {
            throw new IllegalStateException("Got event from unknown private agent: " + privateAgentName);
        }

        return new CadfPrivateAgentServiceEntryEvent(action, agentServiceEntryId, agentServiceEntryState);
    }
}
