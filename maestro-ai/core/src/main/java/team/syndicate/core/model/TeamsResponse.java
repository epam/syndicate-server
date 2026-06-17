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
import java.util.function.Consumer;

public class TeamsResponse extends ChatResponse {
    private final String link;
    private final String templateContent;
    private final String channelId;
    private final Consumer<ResourceResponse> callbackHandler;

    private TeamsResponse(String text, Map<String, Object> placeholders, String templateName) {
        this(text, placeholders, templateName, null, null, null, null);
    }

    private TeamsResponse(String text, Map<String, Object> placeholders, String templateName, String link,
                          String templateContent, String channelId, Consumer<ResourceResponse> callbackHandler) {
        super(text, placeholders, templateName, ChatType.BOT_MESSAGE);
        this.link = link;
        this.templateContent = templateContent;
        this.channelId = channelId;
        this.callbackHandler = callbackHandler;
    }

    public String getLink() {
        return link;
    }

    public String getTemplateContent() {
        return templateContent;
    }

    public String getChannelId() {
        return channelId;
    }

    public Consumer<ResourceResponse> getCallbackHandler() {
        return callbackHandler;
    }

    public static TeamsResponse empty() {
        return new TeamsResponse(null, null, null, null, null, null, null);
    }

    public static TeamsResponse botMessage(String text) {
        return new TeamsResponse(text, Collections.emptyMap(), null);
    }

    public static TeamsResponse botMessage(String text, Map<String, Object> placeholders) {
        return new TeamsResponse(text, placeholders, null);
    }

    public static TeamsResponse botMessageWithTemplate(String text, Map<String, Object> placeholders, String templateName) {
        return new TeamsResponse(text, placeholders, templateName);
    }

    public static TeamsResponse withCallback(String text, Map<String, Object> placeholders, String link,
                                             String templateContent, String channelId, Consumer<ResourceResponse> callbackHandler) {
        return new TeamsResponse(text, placeholders, null, link, templateContent,
                channelId, callbackHandler);
    }
}

