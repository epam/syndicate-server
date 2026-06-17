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

import team.syndicate.entity.db.reporting.UserMailTemplate;

public class UserMailTemplateDetails {
    
    private UserMailTemplate mailTemplateInfo;
    private String content;

    public UserMailTemplate getMailTemplateInfo() {
        return mailTemplateInfo;
    }

    public UserMailTemplateDetails withMailTemplateInfo(UserMailTemplate mailTemplateInfo) {
        this.mailTemplateInfo = mailTemplateInfo;
        return this;
    }

    public String getContent() {
        return content;
    }

    public UserMailTemplateDetails withContent(String content) {
        this.content = content;
        return this;
    }
}
