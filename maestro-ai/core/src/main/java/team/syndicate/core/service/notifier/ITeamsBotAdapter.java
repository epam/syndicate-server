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

package team.syndicate.core.service.notifier;

import com.microsoft.bot.schema.Activity;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.ChatType;
import team.syndicate.core.model.TeamsResponse;

import java.util.List;
import java.util.Map;

/**
 * @author Serhii Akhmetshin
 * Created: 04/07/2024
 */
public interface ITeamsBotAdapter<R extends TeamsResponse> extends INotificationAdapter<R> {

    void publishToThread(ChatRequest request, Activity activity, String threadId);

    void publishToThread(String serviceUrl, Activity activity, String threadId);

    void downloadAndPublishImageAttachmentToThread(String activityId, List<String> attachmentLinks, String serviceUrl, String threadId);

    void publishImageAttachmentToThread(String activityId,
                                        List<byte[]> attachments,
                                        String serviceUrl,
                                        String threadId);

    byte[] getImageAttachmentData(String attachmentLink);

    void privateMessage(String triggerId, String template, Map<String, Object> placeholders, String serviceUrl,
                        String tenantId, String targetId);

    @Override
    default ChatType getAdapterType() {
        return ChatType.BOT_MESSAGE;
    }

    @Override
    default R convert(ChatResponse response) {
        if (response instanceof TeamsResponse) {
            return (R) response;
        } else {
            throw new IllegalArgumentException("Response must be an instance of TeamsResponse");
        }
    }
}
