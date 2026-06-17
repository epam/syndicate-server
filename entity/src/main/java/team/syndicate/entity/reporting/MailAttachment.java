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

package team.syndicate.entity.reporting;

/**
 * @author Serhii Akhmetshin
 * Created: 03/07/2025
 */
public class MailAttachment {

    private String fileName;
    private String contentId;
    private String mimeType;
    private String attachmentId;
    private byte[] data;

    public String getContentId() {
        return contentId;
    }

    public MailAttachment withContentId(String contentId) {
        this.contentId = contentId;
        return this;
    }

    public String getAttachmentId() {
        return attachmentId;
    }

    public String getFileName() {
        return fileName;
    }

    public String getMimeType() {
        return mimeType;
    }

    public byte[] getData() {
        return data;
    }

    public MailAttachment withFileName(String fn) {
        this.fileName = fn;
        return this;
    }

    public MailAttachment withAttachmentId(String attachmentId) {
        this.attachmentId = attachmentId;
        return this;
    }

    public MailAttachment withMimeType(String mt) {
        this.mimeType = mt;
        return this;
    }

    public MailAttachment withData(byte[] d) {
        this.data = d;
        return this;
    }
}