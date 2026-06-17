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

package team.syndicate.integration.component.controller.reporting.request;

import java.util.Set;

public class SendMailRequest {

    private ReceiverList receiverList;
    private String subject;
    private String notificationId;
    private Object dataModel;
    private Long timestamp;

    public ReceiverList getReceiverList() {
        return receiverList;
    }

    public String getSubject() {
        return subject;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public Object getDataModel() {
        return dataModel;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public static class ReceiverList {
        private Set<String> to;
        private Set<String> cc;
        private Set<String> bcc;

        public Set<String> getTo() {
            return to;
        }

        public void setTo(Set<String> to) {
            this.to = to;
        }

        public Set<String> getCc() {
            return cc;
        }

        public void setCc(Set<String> cc) {
            this.cc = cc;
        }

        public Set<String> getBcc() {
            return bcc;
        }

        public void setBcc(Set<String> bcc) {
            this.bcc = bcc;
        }
    }
}
