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

package team.syndicate.integration.processor.impl;

import io.maestro3.sdk.v3.core.M3ApiAction;
import io.maestro3.sdk.v3.request.IRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.component.context.Requester;
import team.syndicate.integration.processor.IChatSupportedProcessor;

public abstract class AbstractChatRequestProcessor<REQ extends IRequest, CHAT_REQ, RES> extends AbstractApiRequestProcessor<REQ, RES>
        implements IChatSupportedProcessor<REQ, RES> {

    private static final Logger LOG = LoggerFactory.getLogger(AbstractChatRequestProcessor.class);
    private final Class<?> chatRequest;
    private final boolean supportHandler;

    public AbstractChatRequestProcessor(Class<REQ> requestClass,
                                        Class<CHAT_REQ> chatRequest,
                                        boolean supportHandler) {
        super(requestClass);
        this.chatRequest = chatRequest;
        this.supportHandler = supportHandler;
    }

    public AbstractChatRequestProcessor(Class<REQ> requestClass,
                                        Class<CHAT_REQ> chatRequest) {
        super(requestClass);
        this.chatRequest = chatRequest;
        this.supportHandler = false;
    }

    public AbstractChatRequestProcessor(Class<REQ> requestClass) {
        super(requestClass);
        this.chatRequest = requestClass;
        this.supportHandler = false;
    }

    @Override
    public RES handleChatRequest(M3ApiAction action, Requester requester) {
        LOG.trace("Received request to {}", requestClass.getName());
        REQ request = convertToRequest(action);
        RequestContext requestContext = new RequestContext(requester, regionService, tenantService);
        return processRequest(request, requestContext);
    }

    @Override
    public Class<?> getRequestClass() {
        return chatRequest;
    }

    @Override
    public boolean isSupportHandler() {
        return supportHandler;
    }
}
