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

package team.syndicate.integration.component.controller.reporting.response;

import team.syndicate.entity.db.reporting.UserMailTemplate;
import team.syndicate.entity.reporting.UserMailTemplateDetails;

import java.util.Date;

public class UserMailTemplateDetailedResponse {

    private final String notificationId;
    private final String description;
    private final String content;
    private final Date createdAt;
    private final Date updatedAt;

    public UserMailTemplateDetailedResponse(UserMailTemplateDetails templateDetails) {
        final UserMailTemplate mailTemplate = templateDetails.getMailTemplateInfo();
        this.notificationId = mailTemplate.getNotificationId();
        this.description = mailTemplate.getDescription();
        this.createdAt = mailTemplate.getCreatedAt();
        this.updatedAt = mailTemplate.getUpdatedAt();
        this.content = templateDetails.getContent();
    }

    public String getNotificationId() {
        return notificationId;
    }

    public String getDescription() {
        return description;
    }

    public String getContent() {
        return content;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }
}
