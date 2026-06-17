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
import team.syndicate.entity.db.auth.SdkKey;
import team.syndicate.management.service.ISdkKeyService;
import team.syndicate.utils.Asserts;

import java.util.Optional;

@Service
public class SdkKeyService implements ISdkKeyService {

    private final ISdkKeyDao sdkKeyDao;

    @Autowired
    public SdkKeyService(ISdkKeyDao sdkKeyDao) {
        this.sdkKeyDao = sdkKeyDao;
    }

    @Override
    public Optional<SdkKey> findByAccessKey(String accessKey) {
        Asserts.notBlank(accessKey, SdkKey.Fields.ACCESS_KEY);

        return sdkKeyDao.findByAccessKey(accessKey, false);
    }

    @Override
    public Optional<String> getOwnerByAccessKey(String accessKey) {
        Asserts.notBlank(accessKey, SdkKey.Fields.ACCESS_KEY);
        return sdkKeyDao.getOwnerByAccessKey(accessKey, false)
                .map(SdkKey::getPrincipal);
    }

    @Override
    public boolean isKeyExist(String accessKey) {
        Asserts.notBlank(accessKey, SdkKey.Fields.ACCESS_KEY);

        return sdkKeyDao.isKeyExist(accessKey);
    }
}
