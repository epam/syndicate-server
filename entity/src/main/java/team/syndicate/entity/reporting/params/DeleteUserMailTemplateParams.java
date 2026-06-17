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

import team.syndicate.entity.validation.ValidNotificationId;
import team.syndicate.entity.validation.ValidOwner;

public class DeleteUserMailTemplateParams {

    @ValidOwner
    private String owner;
    @ValidNotificationId
    private String notificationId;

    public String getOwner() {
        return owner;
    }

    public DeleteUserMailTemplateParams withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public DeleteUserMailTemplateParams withNotificationId(String notificationId) {
        this.notificationId = notificationId;
        return this;
    }
}
