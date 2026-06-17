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

package team.syndicate.management.reporting.job;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class MailJobExecutor {

    private final MailJobManager mailJobManager;

    @Autowired
    public MailJobExecutor(MailJobManager mailJobManager) {
        this.mailJobManager = mailJobManager;
    }

    @Scheduled(fixedDelayString = "${mail.job.executor.delay:5000}", initialDelay = 60_000)
    public void executeNextSchedulePendingJob() {
        mailJobManager.executeNextPendingJob();
    }

    @Scheduled(cron = "0 0 14 * * ?")
    public void clearExecutedJobs() {
        mailJobManager.clearExecutedJobs();
    }
}
