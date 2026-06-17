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

package team.syndicate.management.service;

import team.syndicate.entity.db.reporting.UserMailTemplate;

import java.util.Collection;
import java.util.Optional;

public interface IUserMailTemplateService {
    boolean exists(String owner, String notificationId);

    void save(UserMailTemplate userMailTemplate);

    Collection<UserMailTemplate> list(String owner);

    Optional<UserMailTemplate> find(String owner, String notificationId);

    void update(UserMailTemplate userMailTemplate);

    void remove(UserMailTemplate userMailTemplate);

    Optional<UserMailTemplate> find(String id);
}
