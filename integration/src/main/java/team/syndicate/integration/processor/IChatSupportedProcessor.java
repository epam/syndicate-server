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

package team.syndicate.integration.processor;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.core.M3ApiAction;
import team.syndicate.integration.component.context.Requester;

public interface IChatSupportedProcessor<REQ, RES> extends IApiRequestProcessor {

    RES handleChatRequest(M3ApiAction action, Requester requester);

    Class<?> getRequestClass();

    default Object convertResponse(RES response) {
        return response;
    }

    @Override
    default ActionType getActionType() {
        return null;
    }

    boolean isSupportHandler();

}
