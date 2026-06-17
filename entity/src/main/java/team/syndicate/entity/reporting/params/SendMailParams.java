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

package team.syndicate.entity.reporting.params;

import io.maestro3.job.engine.model.IJob;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import team.syndicate.entity.reporting.MailAttachment;
import team.syndicate.entity.reporting.MailReceiverList;
import team.syndicate.entity.validation.ValidNotificationId;
import team.syndicate.entity.validation.ValidOwner;

import java.util.List;

public class SendMailParams {

    @NotNull(message = "Receiver list must not be null")
    private MailReceiverList receiverList;
    @NotBlank(message = "Subject must not be blank")
    private String subject;
    private String replyTo;
    private String inReplyTo;
    @ValidOwner
    private String owner;
    @ValidNotificationId
    private String notificationId;
    private Object dataModel;
    private Long timestamp;
    private List<MailAttachment> mailAttachments;
    private int priority = IJob.DEFAULT_PRIORITY_VALUE;

    public String getInReplyTo() {
        return inReplyTo;
    }

    public SendMailParams withInReplyTo(String inReplyTo) {
        this.inReplyTo = inReplyTo;
        return this;
    }

    public String getReplyTo() {
        return replyTo;
    }

    public SendMailParams withReplyTo(String replyTo) {
        this.replyTo = replyTo;
        return this;
    }

    public List<MailAttachment> getMailAttachments() {
        return mailAttachments;
    }

    public SendMailParams withMailAttachments(List<MailAttachment> mailAttachments) {
        this.mailAttachments = mailAttachments;
        return this;
    }

    public MailReceiverList getReceiverList() {
        return receiverList;
    }

    public SendMailParams withReceiverList(MailReceiverList receiverList) {
        this.receiverList = receiverList;
        return this;
    }

    public String getSubject() {
        return subject;
    }

    public SendMailParams withSubject(String subject) {
        this.subject = subject;
        return this;
    }

    public String getOwner() {
        return owner;
    }

    public SendMailParams withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public SendMailParams withNotificationId(String notificationId) {
        this.notificationId = notificationId;
        return this;
    }

    public Object getDataModel() {
        return dataModel;
    }

    public SendMailParams withDataModel(Object dataModel) {
        this.dataModel = dataModel;
        return this;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public SendMailParams withTimestamp(Long timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    public int getPriority() {
        return priority;
    }

    public SendMailParams withPriority(int priority) {
        this.priority = priority;
        return this;
    }
}
