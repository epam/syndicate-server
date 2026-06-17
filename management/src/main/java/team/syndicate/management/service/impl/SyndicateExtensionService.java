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
import team.syndicate.dao.repository.ISyndicateExtensionDao;
import team.syndicate.entity.db.extension.SyndicateExtension;
import team.syndicate.management.service.ISyndicateExtensionService;
import team.syndicate.utils.Asserts;
import team.syndicate.utils.HashUtils;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;

@Service
public class SyndicateExtensionService implements ISyndicateExtensionService {

    private final ISyndicateExtensionDao extensionDao;

    @Autowired
    public SyndicateExtensionService(ISyndicateExtensionDao extensionDao) {
        this.extensionDao = extensionDao;
    }

    @Override
    public void save(final SyndicateExtension extension) {
        Asserts.notNull(extension, "extension");
        extensionDao.save(extension);
    }

    @Override
    public void update(final SyndicateExtension extensionFromDb, final SyndicateExtension extension) {
        Asserts.notNull(extensionFromDb, "extensionFromDb");
        Asserts.notNull(extension, "extension");

        try {
            final String dbHash = HashUtils.calculateHash(extensionFromDb);
            final String newHash = HashUtils.calculateHash(extension);
            if (!Objects.equals(dbHash, newHash)) {
                extensionDao.save(extension);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to update extension: " + extension.getExtensionId(), e);
        }
    }

    @Override
    public Optional<SyndicateExtension> findById(final String extensionId) {
        Asserts.notBlank(extensionId, "extensionId");
        return extensionDao.findById(extensionId);
    }

    @Override
    public Collection<SyndicateExtension> findAll() {
        return extensionDao.findAll();
    }
}
