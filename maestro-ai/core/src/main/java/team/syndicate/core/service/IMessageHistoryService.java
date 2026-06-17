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

package team.syndicate.core.service;

import org.springframework.ai.chat.messages.Message;

import java.util.List;

/**
 * @author Serhii Akhmetshin
 * Created: 07/04/2025
 */
public interface IMessageHistoryService {
    void addMessages(String issueId, Message... messages);

    void setMessages(String issueId, Message... messages);

    List<Message> getMessages(String issueId);

    void dropHistory(String issueId);
}
