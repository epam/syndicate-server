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

public class EmailResponse extends ChatResponse {
    private Map<String, byte[]> attachments;

    private EmailResponse(String text, Map<String, Object> placeholders, String templateName, Map<String, byte[]> attachments) {
        super(text, placeholders, templateName, ChatType.EMAIL);
        this.attachments = attachments;
    }

    private EmailResponse(String text, Map<String, Object> placeholders, String templateName) {
        super(text, placeholders, templateName, ChatType.EMAIL);
    }

    public Map<String, byte[]> getAttachments() {
        return attachments;
    }

    public static EmailResponse empty() {
        return new EmailResponse(null, Collections.emptyMap(), null);
    }

    public static EmailResponse botMessage(String text) {
        return new EmailResponse(text, Collections.emptyMap(), null);
    }

    public static EmailResponse botMessage(String text, Map<String, Object> placeholders) {
        return new EmailResponse(text, placeholders, null);
    }

    public static EmailResponse botMessageWithTemplate(String text, Map<String, Object> placeholders, String templateName) {
        return new EmailResponse(text, placeholders, templateName);
    }

    public static EmailResponse botMessageWithTemplate(String text, Map<String, Object> placeholders, String templateName,
                                                       Map<String, byte[]> attachments) {
        return new EmailResponse(text, placeholders, templateName, attachments);
    }
}

