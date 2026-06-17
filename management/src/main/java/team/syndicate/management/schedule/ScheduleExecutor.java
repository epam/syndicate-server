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

package team.syndicate.management.schedule;

import io.maestro3.schedule.engine.service.IScheduleAnalyzer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.schedule.Schedule;

@Service
public class ScheduleExecutor {

    private final ScheduleJobManager scheduleJobManager;
    private final IScheduleAnalyzer<Schedule> scheduleAnalyzer;

    @Autowired
    public ScheduleExecutor(ScheduleJobManager scheduleJobManager, IScheduleAnalyzer<Schedule> scheduleAnalyzer) {
        this.scheduleJobManager = scheduleJobManager;
        this.scheduleAnalyzer = scheduleAnalyzer;
    }

    @Scheduled(fixedDelay = 20_000, initialDelay = 60_000)
    public void executeNextSchedulePendingJob() {
        scheduleJobManager.executeNextPendingJob();
    }

    @Scheduled(fixedRate = 30_000)
    public void processCreateSchedules() {
        scheduleAnalyzer.processSchedules();
    }

    @Scheduled(cron = "0 0 14 * * ?")
    public void clearExecutedJobs() {
        scheduleJobManager.clearExecutedJobs();
    }
}
