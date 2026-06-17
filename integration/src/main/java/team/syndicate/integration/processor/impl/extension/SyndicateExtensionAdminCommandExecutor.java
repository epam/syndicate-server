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
import io.maestro3.sdk.v3.core.StaticPrincipal;
import io.maestro3.sdk.v3.request.ExecuteAdminCommandRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.extension.SyndicateExtension;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.admin.AdminCommandRequest;
import team.syndicate.integration.processor.impl.admin.executor.ICommandExecutor;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.service.ISyndicateExtensionService;

@Component
public class SyndicateExtensionAdminCommandExecutor
        implements ICommandExecutor<SyndicateExtensionRequestWrapper<AdminCommandRequest>, M3RawResult> {

    private final ISyndicateExtensionService extensionService;
    private final IAgentClientFactory clientFactory;

    @Autowired
    public SyndicateExtensionAdminCommandExecutor(ISyndicateExtensionService extensionService,
                                                  IAgentClientFactory clientFactory) {
        this.extensionService = extensionService;
        this.clientFactory = clientFactory;
    }

    @Override
    public M3RawResult execute(SyndicateExtensionRequestWrapper<AdminCommandRequest> wrapper, RequestContext requestContext) {
        final SyndicateExtension extension = extensionService.findById(wrapper.extensionId())
                .orElseThrow(() -> new IllegalStateException(String.format("Syndicate extension %s not found", wrapper.extensionId())));
        return clientFactory.syncClient(extension)
                .adminManager()
                .executeCommand(StaticPrincipal.getPrincipal(), ExecuteAdminCommandRequest.builder()
                        .withType(wrapper.originalRequest().adminActionType())
                        .withParams(wrapper.originalRequest().params())
                        .build());
    }
}
