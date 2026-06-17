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

package team.syndicate.reporting.model;

import team.syndicate.entity.db.parent.Parent;
import team.syndicate.entity.reporting.MailAttachment;
import team.syndicate.entity.reporting.MailReceiverList;

import java.util.ArrayList;
import java.util.List;

public class MailNotification {

    private Parent parent;
    private String from;
    private String replyTo;
    private String inReplyTo;
    private MailReceiverList receiverList;
    private String subject;
    private String owner;
    private String notificationId;
    private Object dataModel;
    private List<MailAttachment> attachments = new ArrayList<>();

    public String getInReplyTo() {
        return inReplyTo;
    }

    public MailNotification withInReplyTo(String inReplyTo) {
        this.inReplyTo = inReplyTo;
        return this;
    }

    public String getReplyTo() {
        return replyTo;
    }

    public MailNotification withReplyTo(String replyTo) {
        this.replyTo = replyTo;
        return this;
    }

    public Parent getParent() {
        return parent;
    }

    public MailNotification withParent(Parent parent) {
        this.parent = parent;
        return this;
    }

    public String getFrom() {
        return from;
    }

    public MailNotification withFrom(String from) {
        this.from = from;
        return this;
    }

    public MailReceiverList getReceiverList() {
        return receiverList;
    }

    public MailNotification withReceiverList(MailReceiverList receiverList) {
        this.receiverList = receiverList;
        return this;
    }

    public String getSubject() {
        return subject;
    }

    public MailNotification withSubject(String subject) {
        this.subject = subject;
        return this;
    }

    public String getOwner() {
        return owner;
    }

    public MailNotification withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public MailNotification withNotificationId(String notificationId) {
        this.notificationId = notificationId;
        return this;
    }

    public Object getDataModel() {
        return dataModel;
    }

    public MailNotification withDataModel(Object dataModel) {
        this.dataModel = dataModel;
        return this;
    }

    public List<MailAttachment> getAttachments() {
        return attachments;
    }

    public MailNotification withAttachments(List<MailAttachment> att) {
        this.attachments = att;
        return this;
    }

    public MailNotification addAttachment(MailAttachment att) {
        attachments.add(att);
        return this;
    }
}
