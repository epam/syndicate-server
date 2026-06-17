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

package team.syndicate.management.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.dao.repository.IUserMailTemplateDao;
import team.syndicate.entity.db.reporting.UserMailTemplate;
import team.syndicate.management.service.IUserMailTemplateService;
import team.syndicate.utils.Asserts;

import java.util.Collection;
import java.util.Date;
import java.util.Optional;

@Service
public class UserMailTemplateService implements IUserMailTemplateService {

    private final IUserMailTemplateDao userMailTemplateDao;

    @Autowired
    public UserMailTemplateService(IUserMailTemplateDao userMailTemplateDao) {
        this.userMailTemplateDao = userMailTemplateDao;
    }

    @Override
    public boolean exists(final String owner, final String notificationId) {
        Asserts.notBlank(owner, "owner");
        Asserts.notBlank(notificationId, "notificationId");
        return userMailTemplateDao.exists(owner, notificationId);
    }

    @Override
    public void save(final UserMailTemplate userMailTemplate) {
        Asserts.notNull(userMailTemplate, "userMailTemplate");
        userMailTemplateDao.save(userMailTemplate);
    }

    @Override
    public Collection<UserMailTemplate> list(final String owner) {
        Asserts.notBlank(owner, "owner");
        return userMailTemplateDao.list(owner);
    }

    @Override
    public Optional<UserMailTemplate> find(final String owner, final String notificationId) {
        Asserts.notBlank(owner, "owner");
        Asserts.notBlank(notificationId, "notificationId");
        return userMailTemplateDao.find(owner, notificationId);
    }

    @Override
    public void update(final UserMailTemplate userMailTemplate) {
        Asserts.notNull(userMailTemplate, "userMailTemplate");
        userMailTemplate.withUpdatedAt(new Date());
        userMailTemplateDao.save(userMailTemplate);
    }

    @Override
    public void remove(final UserMailTemplate userMailTemplate) {
        Asserts.notNull(userMailTemplate, "userMailTemplate");
        userMailTemplateDao.remove(userMailTemplate);
    }

    @Override
    public Optional<UserMailTemplate> find(final String id) {
        Asserts.notBlank(id, "id");
        return userMailTemplateDao.findById(id);
    }
}
