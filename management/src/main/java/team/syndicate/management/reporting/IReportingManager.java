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

package team.syndicate.management.reporting;

import team.syndicate.entity.db.reporting.UserMailTemplate;
import team.syndicate.entity.reporting.SystemSharedResource;
import team.syndicate.entity.reporting.UserMailTemplateDetails;
import team.syndicate.entity.reporting.params.CreateUserMailTemplateParams;
import team.syndicate.entity.reporting.params.DeleteUserMailTemplateParams;
import team.syndicate.entity.reporting.params.GetSystemSharedResourceParams;
import team.syndicate.entity.reporting.params.GetUserMailTemplateParams;
import team.syndicate.entity.reporting.params.ListUserMailTemplatesParams;
import team.syndicate.entity.reporting.params.SendMailParams;
import team.syndicate.entity.reporting.params.UpdateUserMailTemplateParams;

import java.util.Collection;

public interface IReportingManager {
    UserMailTemplate createUserTemplate(CreateUserMailTemplateParams params);

    Collection<UserMailTemplate> listUserTemplates(ListUserMailTemplatesParams params);

    UserMailTemplateDetails getUserTemplate(GetUserMailTemplateParams params);

    UserMailTemplate updateUserTemplate(UpdateUserMailTemplateParams params);

    void deleteUserTemplate(DeleteUserMailTemplateParams params);

    Collection<SystemSharedResource> listSystemSharedResources();

    SystemSharedResource getSystemSharedResource(GetSystemSharedResourceParams params);

    byte[] getSystemSharedResourceContent(GetSystemSharedResourceParams params);

    void sendMail(SendMailParams params);
}
