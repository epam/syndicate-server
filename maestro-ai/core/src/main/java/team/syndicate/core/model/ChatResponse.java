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

package team.syndicate.core.model;

import java.util.Collections;
import java.util.Map;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */
public abstract class ChatResponse {
    private final String text;
    private final Map<String, Object> placeholders;
    private final String templateName;
    private final ChatType chatType;

    protected ChatResponse(String text, Map<String, Object> placeholders, String templateName, ChatType chatType) {
        this.text = text;
        this.placeholders = placeholders;
        this.templateName = templateName;
        this.chatType = chatType;
    }

    public String getText() {
        return text;
    }

    public Map<String, Object> getPlaceholders() {
        return placeholders;
    }

    public String getTemplateName() {
        return templateName;
    }

    public ChatType getChatType() {
        return chatType;
    }
}
