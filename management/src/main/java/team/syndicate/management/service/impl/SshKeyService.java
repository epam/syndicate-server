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
import team.syndicate.dao.repository.ISshKeyDao;
import team.syndicate.entity.db.ssh_key.SshKey;
import team.syndicate.entity.ssh_key.params.DescribeSshKeysParams;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.service.ISshKeyService;
import team.syndicate.utils.Asserts;

import java.util.Collection;
import java.util.Optional;

@Service
public class SshKeyService implements ISshKeyService {

    private final ISshKeyDao sshKeyDao;

    @Autowired
    public SshKeyService(ISshKeyDao sshKeyDao) {
        this.sshKeyDao = sshKeyDao;
    }

    @Override
    public Optional<SshKey> findByOwnerAndName(String owner, String name) {
        Asserts.notBlank(owner, "owner");
        Asserts.notBlank(name, "name");

        return sshKeyDao.findByOwnerAndName(owner, name);
    }

    @Override
    public SshKey findByOwnerAndNameOrThrowException(final String owner, final String name) {
        return findByOwnerAndName(owner, name)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("SSH key with name %s not found for user %s", name, owner)));
    }

    @Override
    public boolean isKeyExist(final String name) {
        Asserts.notBlank(name, "name");

        return sshKeyDao.isKeyExist(name);
    }

    @Override
    public void save(SshKey sshKey) {
        Asserts.notNull(sshKey, "sshKey");
        sshKeyDao.save(sshKey);
    }

    @Override
    public Optional<SshKey> findByPublicPart(final String publicPart) {
        Asserts.notBlank(publicPart, "publicPart");
        return sshKeyDao.findByPublicPart(publicPart);
    }

    @Override
    public void delete(final SshKey sshKey) {
        Asserts.notNull(sshKey, "sshKey");
        sshKeyDao.delete(sshKey);
    }

    @Override
    public Collection<SshKey> list(final DescribeSshKeysParams params) {
        Asserts.notNull(params, "params");
        Asserts.notBlank(params.getOwner(), "params.owner");
        return sshKeyDao.list(params);
    }
}
