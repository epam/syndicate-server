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

package team.syndicate.core.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.service.IMessageHistoryService;
import team.syndicate.core.service.IPersistentContextStorage;
import team.syndicate.utils.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 07/04/2025
 */
@Service
public class MessageHistoryService implements IMessageHistoryService {
    private static final Logger LOG = LoggerFactory.getLogger(MessageHistoryService.class);
    private static final TypeReference<List<Map<String, String>>> MAP_TYPE_REFERENCE = new TypeReference<>() {
    };
    private static final String TYPE = "t";
    private static final String MESSAGE = "m";
    private static final String PREFIX = "history:";
    private final IPersistentContextStorage persistentContextStorage;

    @Autowired
    public MessageHistoryService(IPersistentContextStorage persistentContextStorage) {
        this.persistentContextStorage = persistentContextStorage;
    }

    @Override
    public void addMessages(String issueId, Message... messages) {
        int length = messages.length;
        LOG.trace("Add messages({}) for issue {}", length, issueId);
        List<Map<String, String>> msgs = persistentContextStorage.get(PREFIX + issueId, MAP_TYPE_REFERENCE);
        if (CollectionUtils.isEmpty(msgs)) {
            msgs = new ArrayList<>();
        }
        for (Message message : messages) {
            msgs.add(Map.of(TYPE, message.getMessageType().name(),
                    MESSAGE, message.getText()));
        }
        persistentContextStorage.put(PREFIX + issueId, msgs);
    }

    @Override
    public void setMessages(String issueId, Message... messages) {
        int length = messages.length;
        LOG.trace("Set messages({}) for issue {}", length, issueId);
        List<Map<String, String>> msgs = new ArrayList<>();
        for (Message message : messages) {
            msgs.add(Map.of(TYPE, message.getMessageType().name(),
                    MESSAGE, message.getText()));
        }
        persistentContextStorage.put(PREFIX + issueId, msgs);
    }

    @Override
    public List<Message> getMessages(String issueId) {
        LOG.trace("Receiving messages for issue {}", issueId);
        List<Map<String, String>> msgs = persistentContextStorage.get(PREFIX + issueId, MAP_TYPE_REFERENCE);
        if (CollectionUtils.isEmpty(msgs)) {
            return new ArrayList<>();
        }
        return msgs.stream()
                .filter(m -> Set.of(MessageType.USER.name(), MessageType.SYSTEM.name(), MessageType.ASSISTANT.name())
                        .contains(m.get(TYPE)))
                .map(m -> switch (MessageType.valueOf(m.get(TYPE))) {
                    case MessageType.USER -> new UserMessage(m.get(MESSAGE));
                    case MessageType.ASSISTANT -> new AssistantMessage(m.get(MESSAGE));
                    case MessageType.SYSTEM -> new SystemMessage(m.get(MESSAGE));
                    default -> throw new IllegalStateException("Unexpected value: " + m.get(TYPE));
                })
                .collect(Collectors.toList());
    }

    @Override
    public void dropHistory(String issueId) {
        LOG.trace("Dropped messages for issue {}", issueId);
        persistentContextStorage.delete(PREFIX + issueId);
    }
}
