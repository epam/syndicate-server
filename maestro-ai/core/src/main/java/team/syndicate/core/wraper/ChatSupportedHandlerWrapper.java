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

package team.syndicate.core.wraper;

import io.maestro3.sdk.v3.core.M3ApiAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import team.syndicate.integration.component.context.Requester;
import team.syndicate.integration.processor.IChatSupportedProcessor;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.utils.JsonUtils;

import java.util.Collections;
import java.util.Map;
import java.util.function.Function;

/**
 * @author Serhii Akhmetshin
 * Created: 20/05/2024
 */
public class ChatSupportedHandlerWrapper implements Function<Object, Object> {
    private static final Logger LOG = LoggerFactory.getLogger(ChatSupportedHandlerWrapper.class);
    private final IChatSupportedProcessor handler;
    private final String email;

    public ChatSupportedHandlerWrapper(IChatSupportedProcessor handler, String email) {
        this.handler = handler;
        this.email = email;
    }

    @Override
    public Object apply(Object request) {
        try {
            Map<String, Object> params = Collections.singletonMap("body", JsonUtils.convertToJson(request));
            M3ApiAction action = new M3ApiAction(handler.getActionType(), params);
            Object result = handler.handleChatRequest(action, new Requester(email));
            return handler.convertResponse(result);
        } catch (BadRequestException ex) {
            LOG.warn("Received bad chat request", ex);
            return ex.getMessage();
        } catch (Exception ex) {
            LOG.error("Failed to process chat request", ex);
            return "Incorrect param. Please check that user pass valid parameters";
        }
    }
}
