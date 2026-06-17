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

import io.maestro3.job.engine.AbstractJobManager;
import io.maestro3.job.engine.IDbJobService;
import io.maestro3.job.engine.JobManagerConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.management.multithreading.NamedThreadFactory;

import java.util.List;

@Component
public class MailJobManager extends AbstractJobManager<MailJobProcessor, Object> {

    @Autowired
    public MailJobManager(IDbJobService<Object> jobService,
                          List<MailJobProcessor> jobProcessors) {
        super(jobService, jobProcessors, JobManagerConfiguration.builder()
                .withThreadFactory(new NamedThreadFactory("mail-job-processing"))
                .withMaxConcurrentTasks(5)
                .withPostponeCount(5)
                .withPostponeMinutes(15)
                .withJobsLifeTimeDays(7)
                .withExecutionApprover(() -> true)
                .withPrioritySort(true)
                .build());
    }
}
