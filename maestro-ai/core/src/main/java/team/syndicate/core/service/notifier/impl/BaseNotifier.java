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

package team.syndicate.core.service.notifier.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.ChatType;
import team.syndicate.core.service.notifier.INotificationAdapter;
import team.syndicate.core.service.notifier.IResponseNotifier;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 04/07/2024
 */
@Service
public class BaseNotifier implements IResponseNotifier {
    private static final Logger LOG = LoggerFactory.getLogger(BaseNotifier.class);

    private final Map<ChatType, INotificationAdapter<? extends ChatResponse>> adapterMap;

    @Autowired
    public BaseNotifier(List<INotificationAdapter<? extends ChatResponse>> adapters) {
        this.adapterMap = adapters.stream()
                .collect(Collectors.toMap(INotificationAdapter::getAdapterType, Function.identity()));
    }

    @Override
    public void send(ChatRequest request, List<ChatResponse> response) {
        for (ChatResponse chatResponse : response) {
            INotificationAdapter<? extends ChatResponse> adapter = adapterMap.get(chatResponse.getChatType());
            if (adapter == null) {
                throw new IllegalArgumentException("Filed to find adapter for chat type " + chatResponse.getChatType());
            }
            LOG.info("Sending response to {} using adapter {}", request.getId(), adapter.getAdapterType());
            sendWithAdapter(adapter, request, chatResponse);
        }
    }

    private <T extends ChatResponse> void sendWithAdapter(INotificationAdapter<T> adapter,
                                                          ChatRequest request, ChatResponse response) {
        T converted = adapter.convert(response);
        adapter.sendMessage(request, converted);
    }
}
