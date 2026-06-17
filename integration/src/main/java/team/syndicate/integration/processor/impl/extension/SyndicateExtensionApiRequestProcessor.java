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

package team.syndicate.integration.processor.impl.extension;

import io.maestro3.sdk.v3.core.M3RawResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.integration.component.RawAction;
import team.syndicate.integration.component.context.Requester;
import team.syndicate.integration.processor.IRequestProcessor;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.service.ISyndicateExtensionService;

@Component
public class SyndicateExtensionApiRequestProcessor implements IRequestProcessor<SyndicateExtensionRequestWrapper<RawAction>> {

    private final ISyndicateExtensionService extensionService;
    private final IAgentClientFactory clientFactory;

    @Autowired
    public SyndicateExtensionApiRequestProcessor(ISyndicateExtensionService extensionService, IAgentClientFactory clientFactory) {
        this.extensionService = extensionService;
        this.clientFactory = clientFactory;
    }

    @Override
    public M3RawResult processAction(SyndicateExtensionRequestWrapper<RawAction> action, Requester requester) {
        return null; // todo
    }
}
