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

import com.microsoft.bot.schema.Activity;
import io.maestro3.sdk.internal.Pair;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.entity.db.user.User;

import java.util.List;

/**
 * @author Serhii Akhmetshin
 * Created: 04/07/2024
 */
public class ChatRequest {
    private User requester;
    private String authHeader;
    private String subject;
    private String message;
    private String rawMessage;
    private Activity activity;
    private CommandEnum command;
    private Type type;
    private String id;
    private boolean updateEvent;
    private SupportedLanguage langCode;
    private Issue issue;
    private List<ImageAttachment> imagesAttachments;
    private ChatType chatType;

    public ChatRequest() {
    }

    public ChatRequest(String authHeader, User requester, String subject, String message, Activity activity,
                       CommandEnum command, String id, SupportedLanguage langCode, ChatType chatType,
                       Issue issue, boolean updateEvent) {
        this.updateEvent = updateEvent;
        this.subject = subject;
        this.langCode = langCode;
        this.issue = issue;
        this.authHeader = authHeader;
        this.requester = requester;
        this.message = message;
        this.activity = activity;
        this.command = command;
        this.id = id;
        this.chatType = chatType;
    }

    public ChatRequest(ChatRequest request) {
        this.authHeader = request.authHeader;
        this.requester = request.requester;
        this.subject = request.subject;
        this.message = request.message;
        this.rawMessage = request.rawMessage;
        this.activity = request.activity;
        this.langCode = request.langCode;
        this.command = request.command;
        this.id = request.id;
        this.type = request.type;
        this.imagesAttachments = request.imagesAttachments;
        this.chatType = request.chatType;
        this.issue = request.issue;
    }

    public boolean isUpdateEvent() {
        return updateEvent;
    }

    public void setUpdateEvent(boolean updateEvent) {
        this.updateEvent = updateEvent;
    }

    public SupportedLanguage getLangCode() {
        return langCode;
    }

    public void setLangCode(SupportedLanguage langCode) {
        this.langCode = langCode;
    }

    public String getRawMessage() {
        return rawMessage;
    }

    public void setRawMessage(String rawMessage) {
        this.rawMessage = rawMessage;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public List<ImageAttachment> getImagesAttachments() {
        return imagesAttachments;
    }

    public void setImagesAttachments(List<ImageAttachment> imagesAttachments) {
        this.imagesAttachments = imagesAttachments;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public String getAuthHeader() {
        return authHeader;
    }

    public void setAuthHeader(String authHeader) {
        this.authHeader = authHeader;
    }

    public User getRequester() {
        return requester;
    }

    public void setRequester(User requester) {
        this.requester = requester;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Activity getActivity() {
        return activity;
    }

    public void setActivity(Activity activity) {
        this.activity = activity;
    }

    public CommandEnum getCommand() {
        return command;
    }

    public void setCommand(CommandEnum command) {
        this.command = command;
    }

    public ChatType getChatType() {
        return chatType;
    }

    public void setChatType(ChatType chatType) {
        this.chatType = chatType;
    }

    public Issue getIssue() {
        return issue;
    }

    public void setIssue(Issue issue) {
        this.issue = issue;
    }

    public enum Type {
        NOT_RELATED("not_related"),
        NORMAL("normal", "4"),
        CRITICAL("critical", "3");

        private final String from;
        private final String ticketPriority;

        Type(String from) {
            this.from = from;
            this.ticketPriority = null;
        }

        Type(String from, String ticketPriority) {
            this.from = from;
            this.ticketPriority = ticketPriority;
        }


        public String getTicketPriority() {
            return ticketPriority;
        }

        public String getFrom() {
            return from;
        }

        public static Type resolve(String text) {
            for (Type value : Type.values()) {
                if (value.getFrom().equalsIgnoreCase(text)) {
                    return value;
                }
            }
            return NOT_RELATED;
        }
    }
}
