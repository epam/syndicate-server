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

package team.syndicate.integration.processor.impl.audit;

import io.maestro3.cadf.model.CadfAuditEvent;
import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.request.audit.SaveCadfEventRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.audit.cadf.manager.ICadfEventManager;
import team.syndicate.utils.Asserts;

@Component
public class SaveCadfEventProcessor extends AbstractApiRequestProcessor<SaveCadfEventRequest, Void> {

    private final ICadfEventManager cadfEventManager;

    @Autowired
    public SaveCadfEventProcessor(ICadfEventManager cadfEventManager) {
        super(SaveCadfEventRequest.class);
        this.cadfEventManager = cadfEventManager;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.SAVE_CADF_EVENT;
    }

    @Override
    protected Void processRequest(SaveCadfEventRequest request, RequestContext requestContext) {
        CadfAuditEvent cadfEvent = request.getEvent();
        Asserts.notNull(cadfEvent, "event");
        String qualifier = request.getQualifier();
        Asserts.notBlank(qualifier, "qualifier");

        cadfEventManager.onCadfEvent(cadfEvent, qualifier);
        return null;
    }
}
