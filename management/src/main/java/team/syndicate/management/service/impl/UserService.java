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
import team.syndicate.dao.repository.ISdkKeyDao;
import team.syndicate.dao.repository.IUserDao;
import team.syndicate.entity.db.auth.SdkKey;
import team.syndicate.entity.db.user.User;
import team.syndicate.management.service.IUserService;
import team.syndicate.utils.Asserts;

import java.util.Optional;

@Service
public class UserService implements IUserService {

    private final IUserDao userDao;
    private final ISdkKeyDao sdkKeyDao;

    @Autowired
    public UserService(IUserDao userDao, ISdkKeyDao sdkKeyDao) {
        this.userDao = userDao;
        this.sdkKeyDao = sdkKeyDao;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        Asserts.notBlank(email, "email");
        return userDao.findByEmail(email);
    }

    @Override
    public Optional<User> findByName(String name) {
        Asserts.notBlank(name, "name");
        return userDao.findByName(name);
    }

    @Override
    public Optional<User> findByAccessKey(String accessKey) {
        Asserts.notBlank(accessKey, "accessKey");
        return sdkKeyDao.findByAccessKey(accessKey, false)
                .map(SdkKey::getPrincipal)
                .flatMap(this::findByEmail);
    }

    @Override
    public Optional<User> findByAad(String aadId) {
        Asserts.notBlank(aadId, "aadId");
        return userDao.findByAad(aadId);
    }

    @Override
    public Optional<User> findById(final String id) {
        Asserts.notBlank(id, "id");
        return userDao.findById(id);
    }
}
