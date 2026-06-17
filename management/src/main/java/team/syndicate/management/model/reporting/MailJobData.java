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

package team.syndicate.management.model.reporting;

import team.syndicate.entity.reporting.MailAttachment;
import team.syndicate.entity.reporting.MailReceiverList;

import java.util.List;

public class MailJobData {

    private String from;
    private String replyTo;
    private String inReplyTo;
    private MailReceiverList receiverList;
    private String subject;
    private String mailTemplateId;
    private Object dataModel;
    private List<MailAttachment> attachments;

    public String getInReplyTo() {
        return inReplyTo;
    }

    public MailJobData withInReplyTo(String inReplyTo) {
        this.inReplyTo = inReplyTo;
        return this;
    }

    public String getReplyTo() {
        return replyTo;
    }

    public MailJobData withReplyTo(String replyTo) {
        this.replyTo = replyTo;
        return this;
    }

    public List<MailAttachment> getAttachments() {
        return attachments;
    }

    public MailJobData withAttachments(List<MailAttachment> attachments) {
        this.attachments = attachments;
        return this;
    }

    public String getFrom() {
        return from;
    }

    public MailJobData withFrom(String from) {
        this.from = from;
        return this;
    }

    public MailReceiverList getReceiverList() {
        return receiverList;
    }

    public MailJobData withReceiverList(MailReceiverList receiverList) {
        this.receiverList = receiverList;
        return this;
    }

    public String getSubject() {
        return subject;
    }

    public MailJobData withSubject(String subject) {
        this.subject = subject;
        return this;
    }

    public String getMailTemplateId() {
        return mailTemplateId;
    }

    public MailJobData withMailTemplateId(String mailTemplateId) {
        this.mailTemplateId = mailTemplateId;
        return this;
    }

    public Object getDataModel() {
        return dataModel;
    }

    public MailJobData withDataModel(Object dataModel) {
        this.dataModel = dataModel;
        return this;
    }
}
