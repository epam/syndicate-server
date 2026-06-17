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

package team.syndicate.management.terraform.integration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.lock.Lock;
import team.syndicate.management.service.ILockService;
import team.syndicate.terraform.engine.management.interfaces.model.ITerraformEngineTemplateInfo;
import team.syndicate.terraform.engine.management.interfaces.service.ITerraformEngineTemplateLockService;
import team.syndicate.terraform.engine.management.model.TerraformTemplateLockInfo;

import java.util.Date;
import java.util.Optional;

@Service
public class TerraformEngineTemplateLockService implements ITerraformEngineTemplateLockService {

    private final ILockService lockService;

    @Autowired
    public TerraformEngineTemplateLockService(ILockService lockService) {
        this.lockService = lockService;
    }

    @Override
    public boolean lockTemplate(final ITerraformEngineTemplateInfo template, final String lockDescription,
                                final Date expiration, final String requester) {
        final String lockType = template.buildLockIdentifier();
        return lockService.lock(lockType, lockDescription, expiration, requester);
    }

    @Override
    public boolean unlockTemplate(ITerraformEngineTemplateInfo template, String lockDescription, String requester) {
        final String lockType = template.buildLockIdentifier();
        return lockService.unlock(lockType, lockDescription, requester);
    }

    @Override
    public boolean prolongTemplateLock(final ITerraformEngineTemplateInfo template, final String lockDescription,
                                       final Date expiration, final String requester) {
        final String lockType = template.buildLockIdentifier();
        return lockService.prolong(lockType, lockDescription, expiration, requester);
    }

    @Override
    public TerraformTemplateLockInfo getTemplateLock(ITerraformEngineTemplateInfo template) {
        final String lockType = template.buildLockIdentifier();
        final Optional<Lock> lock = lockService.get(lockType);
        if (lock.isEmpty()) {
            return null;
        }
        final Lock existingLock = lock.get();
        return new TerraformTemplateLockInfo(existingLock.isSealed(), existingLock.getDescription(), existingLock.getExpiration(),
                existingLock.getRequester());
    }

    @Override
    public void deleteTemplateLock(final ITerraformEngineTemplateInfo template) {
        final String lockType = template.buildLockIdentifier();
        lockService.delete(lockType);
    }
}
