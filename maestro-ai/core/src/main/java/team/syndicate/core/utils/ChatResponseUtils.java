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

package team.syndicate.core.utils;

import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.ChatType;
import team.syndicate.core.model.EmailResponse;
import team.syndicate.core.model.ResourceResponse;
import team.syndicate.core.model.TeamsResponse;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Utility class for creating chat responses based on chat type.
 */
public final class ChatResponseUtils {
    private ChatResponseUtils() {
        // Utility class
    }

    public static ChatResponse botMessage(String text, ChatType chatType) {
        return switch (chatType) {
            case BOT_MESSAGE -> TeamsResponse.botMessage(text);
            case EMAIL -> EmailResponse.botMessage(text);
        };
    }

    public static ChatResponse botMessage(String text, Map<String, Object> placeholders, ChatType chatType) {
        return switch (chatType) {
            case BOT_MESSAGE -> TeamsResponse.botMessage(text, placeholders);
            case EMAIL -> EmailResponse.botMessage(text, placeholders);
        };
    }

    public static ChatResponse botMessageWithTemplate(String text, Map<String, Object> placeholders, String templateName, ChatType chatType) {
        return switch (chatType) {
            case BOT_MESSAGE -> TeamsResponse.botMessageWithTemplate(text, placeholders, templateName);
            case EMAIL -> EmailResponse.botMessageWithTemplate(text, placeholders, templateName);
        };
    }

    public static ChatResponse withCallback(String text, Map<String, Object> placeholders, String link,
                                            String templateContent, String channelId, Consumer<ResourceResponse> callbackHandler, ChatType chatType) {
        if (chatType == ChatType.BOT_MESSAGE) {
            return TeamsResponse.withCallback(text, placeholders, link, templateContent, channelId, callbackHandler);
        }
        throw new UnsupportedOperationException("Callback is only supported for Teams responses");
    }
}
