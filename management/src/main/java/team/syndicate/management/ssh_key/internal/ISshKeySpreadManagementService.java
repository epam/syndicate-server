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

package team.syndicate.management.ssh_key.internal;

import org.springframework.scheduling.annotation.Async;
import team.syndicate.entity.db.ssh_key.SshKey;
import team.syndicate.entity.db.ssh_key.SshKeySpread;
import team.syndicate.management.constant.ExecutorConstants;

import java.util.Collection;

public interface ISshKeySpreadManagementService {

    @Async(ExecutorConstants.SSH_KEY_THREAD_TASK_EXECUTOR)
    void handleSshKeyCreationAsync(SshKey sshKey);

    @Async(ExecutorConstants.SSH_KEY_THREAD_TASK_EXECUTOR)
    void handleSshKeyDeletionAsync(SshKey sshKey,
                                   Collection<SshKeySpread> spreadsToDelete);
}
