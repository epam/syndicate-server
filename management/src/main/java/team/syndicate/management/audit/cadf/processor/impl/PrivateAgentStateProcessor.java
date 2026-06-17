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

package team.syndicate.management.audit.cadf.processor.impl;

import io.maestro3.cadf.converter.ICadfConverter;
import io.maestro3.cadf.model.CadfAuditEvent;
import io.maestro3.cadf.model.CadfResourceTypes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.agent.PrivateAgentInfo;
import team.syndicate.management.audit.cadf.processor.ICadfEventProcessor;
import team.syndicate.management.service.IPrivateAgentService;

import java.util.Optional;

@Component
public class PrivateAgentStateProcessor implements ICadfEventProcessor {

    private final ICadfConverter<PrivateAgentInfo> cadfConverter;
    private final IPrivateAgentService privateAgentService;

    @Autowired
    public PrivateAgentStateProcessor(ICadfConverter<PrivateAgentInfo> cadfConverter,
                                      IPrivateAgentService privateAgentService) {
        this.cadfConverter = cadfConverter;
        this.privateAgentService = privateAgentService;
    }

    @Override
    public String getEventGroup() {
        return CadfResourceTypes.privateAgent().getRelativeUri();
    }

    @Override
    public String getTargetType() {
        return CadfResourceTypes.privateAgent().getRelativeUri();
    }

    @Override
    public void processEvent(CadfAuditEvent cadfEvent) {
        PrivateAgentInfo privateAgentInfo = cadfConverter.unconvert(cadfEvent);
        String agentId = privateAgentInfo.getAgentId();
        boolean forceUpdate = privateAgentInfo.isForceUpdate();

        Optional<PrivateAgentInfo> agentInfoFromDb = privateAgentService.findByAgentId(agentId);
        if (agentInfoFromDb.isEmpty() || forceUpdate) {
            privateAgentService.save(privateAgentInfo);
        } else {
            privateAgentService.update(privateAgentInfo);
        }
    }
}
