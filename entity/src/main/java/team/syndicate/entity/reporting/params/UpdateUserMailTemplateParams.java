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

import jakarta.validation.constraints.Size;
import team.syndicate.entity.validation.MaxSize;
import team.syndicate.entity.validation.ValidNotificationId;
import team.syndicate.entity.validation.ValidOwner;

public class UpdateUserMailTemplateParams {

    @ValidOwner
    private String owner;
    @ValidNotificationId
    private String notificationId;
    @MaxSize(max = 10485760, message = "Template content must not exceed 10 MB")
    private String templateContent;
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    public String getOwner() {
        return owner;
    }

    public UpdateUserMailTemplateParams withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public UpdateUserMailTemplateParams withNotificationId(String notificationId) {
        this.notificationId = notificationId;
        return this;
    }

    public String getTemplateContent() {
        return templateContent;
    }

    public UpdateUserMailTemplateParams withTemplateContent(String templateContent) {
        this.templateContent = templateContent;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public UpdateUserMailTemplateParams withDescription(String description) {
        this.description = description;
        return this;
    }
}
