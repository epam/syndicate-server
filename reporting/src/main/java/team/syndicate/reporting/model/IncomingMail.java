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

import java.util.Map;

/**
 * @author Serhii Akhmetshin
 * Created: 03/07/2025
 */
public class IncomingMail extends MailNotification {
    private String htmlBody;
    private String htmlLatestBody;
    private String textBody;
    private byte[] raw;
    private String id;
    private Map<String, String> metadata;

    public String getId() {
        return id;
    }

    public IncomingMail withId(String id) {
        this.id = id;
        return this;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public IncomingMail withMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
        return this;
    }

    public byte[] getRaw() {
        return raw;
    }

    public IncomingMail withRaw(byte[] raw) {
        this.raw = raw;
        return this;
    }

    public String getHtmlLatestBody() {
        return htmlLatestBody;
    }

    public IncomingMail withHtmlLatestBody(String htmlLatestBody) {
        this.htmlLatestBody = htmlLatestBody;
        return this;
    }

    public String getHtmlBody() {
        return htmlBody;
    }

    public IncomingMail withHtmlBody(String htmlBody) {
        this.htmlBody = htmlBody;
        return this;
    }

    public String getTextBody() {
        return textBody;
    }

    public IncomingMail withTextBody(String textBody) {
        this.textBody = textBody;
        return this;
    }
}
