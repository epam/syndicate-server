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
import team.syndicate.dao.repository.ILockDao;
import team.syndicate.entity.db.lock.Lock;
import team.syndicate.management.service.ILockService;
import team.syndicate.utils.Asserts;

import java.util.Date;
import java.util.Objects;
import java.util.Optional;

@Service
public class LockService implements ILockService {

    private final ILockDao lockDao;

    @Autowired
    public LockService(ILockDao lockDao) {
        this.lockDao = lockDao;
    }

    @Override
    public boolean lock(final String lockType, final String lockDescription, final Date expiration, final String requester) {
        Asserts.notBlank(lockType, "lockType");
        Asserts.notNull(expiration, "expiration");
        Asserts.isTrue(new Date().before(expiration), "expiration date is invalid");
        Asserts.notBlank(requester, "requester");

        final Optional<Lock> lock = lockDao.findByType(lockType);
        if (lock.isPresent()) {
            final Lock existingLock = lock.get();
            if (isLocked(existingLock)) {
                return false;
            }

            existingLock.startLock(lockDescription, expiration, requester);
            lockDao.save(existingLock);
            return true;
        }

        final Lock newLock = new Lock(lockType);
        newLock.startLock(lockDescription, expiration, requester);
        lockDao.save(newLock);
        return true;
    }

    @Override
    public boolean unlock(final String lockType, final String lockDescription, final String requester) {
        Asserts.notBlank(lockType, "lockType");
        Asserts.notBlank(requester, "requester");

        final Optional<Lock> lock = lockDao.findByType(lockType);
        if (lock.isEmpty()) {
            return false;
        }
        final Lock existingLock = lock.get();
        if (!isLocked(existingLock) || rejectForUser(existingLock, requester)) {
            return false;
        }

        existingLock.finishLock(lockDescription, requester);
        lockDao.save(existingLock);
        return true;
    }

    @Override
    public boolean prolong(final String lockType, final String lockDescription, final Date expiration, final String requester) {
        Asserts.notBlank(lockType, "lockType");
        Asserts.notNull(expiration, "expiration");
        Asserts.isTrue(new Date().before(expiration), "expiration date is invalid");
        Asserts.notBlank(requester, "requester");

        final Optional<Lock> lock = lockDao.findByType(lockType);
        if (lock.isEmpty()) {
            return false;
        }
        final Lock existingLock = lock.get();
        if (!isLocked(existingLock) || rejectForUser(existingLock, requester)) {
            return false;
        }
        if (expiration.after(existingLock.getExpiration())) {
            existingLock.prolongLock(lockDescription, expiration);
            lockDao.save(existingLock);
            return true;
        }
        return false;
    }

    @Override
    public Optional<Lock> get(final String lockType) {
        Asserts.notBlank(lockType, "lockType");
        final Optional<Lock> lock = lockDao.findByType(lockType);
        if (lock.isEmpty() || !isLocked(lock.get())) {
            return Optional.empty();
        }
        return lock;
    }

    @Override
    public void delete(final String lockType) {
        Asserts.notBlank(lockType, "lockType");
        lockDao.delete(lockType);
    }

    private boolean isLocked(final Lock lock) {
        return Optional.ofNullable(lock)
                .filter(Lock::isSealed)
                .map(Lock::getExpiration)
                .map(date -> date.after(new Date()))
                .orElse(false);
    }

    private boolean rejectForUser(final Lock lock, final String requester) {
        return !Objects.equals(lock.getRequester(), requester);
    }
}
