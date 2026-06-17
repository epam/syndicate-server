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

package team.syndicate.integration.component.amqp.impl;

import io.maestro3.sdk.internal.signer.IM3Signer;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Headers;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import team.syndicate.integration.component.AbstractIntegrationProcessor;
import team.syndicate.integration.component.RawAction;
import team.syndicate.integration.component.amqp.IRabbitMqMessageReceiver;
import team.syndicate.integration.processor.IApiRequestProcessor;
import team.syndicate.integration.processor.impl.admin.action.AdminAction;
import team.syndicate.integration.processor.impl.extension.SyndicateExtensionApiRequestProcessor;
import team.syndicate.management.extension.ExtensionActionsHolder;
import team.syndicate.management.service.ISdkKeyService;

import java.util.Collection;
import java.util.Map;

@Component
public final class RabbitMqAdminMessageReceiver extends AbstractIntegrationProcessor<AdminAction> implements IRabbitMqMessageReceiver {

    @Autowired
    public RabbitMqAdminMessageReceiver(IM3Signer signer,
                                        ISdkKeyService sdkKeyService,
                                        Collection<IApiRequestProcessor> requestProcessors,
                                        SyndicateExtensionApiRequestProcessor extensionApiRequestProcessor,
                                        ExtensionActionsHolder extensionActionsHolder) {
        super(signer, sdkKeyService, requestProcessors, extensionApiRequestProcessor, extensionActionsHolder);
    }

    @RabbitListener(
            id = "admin/sync",
            queues = "${rabbitmq.admin.sync.queue}",
            containerFactory = "adminListenerContainer",
            group = "rabbitReceivers"
    )
    @Override
    public String receiveSyncMessage(@Payload String encryptedPayload,
                                     @Headers Map<String, Object> headers,
                                     Message msg) {
        return processIntegrationRequest(encryptedPayload, headers);
    }

    @RabbitListener(
            id = "admin/async",
            queues = "${rabbitmq.admin.async.queue}",
            containerFactory = "adminListenerContainer",
            group = "rabbitReceivers"
    )
    @Override
    public void receiveAsyncMessage(@Payload String encryptedPayload,
                                    @Headers Map<String, Object> headers,
                                    Message msg) {
        processIntegrationRequest(encryptedPayload, headers);
    }

    @Override
    protected AdminAction convert(final RawAction rawAction) {
        return rawAction.toAdminAction();
    }
}
