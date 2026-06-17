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

import team.syndicate.entity.db.lock.Lock;

import java.util.Date;
import java.util.Optional;

public interface ILockService {
    boolean lock(String lockType, String lockDescription, Date expiration, String requester);

    boolean unlock(String lockType, String lockDescription, String requester);

    boolean prolong(String lockType, String lockDescription, Date expiration, String requester);

    Optional<Lock> get(String lockType);

    void delete(String lockType);
}
