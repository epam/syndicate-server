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

package team.syndicate.management.schedule.impl;

import io.maestro3.job.engine.model.IJob;
import io.maestro3.job.engine.model.IJobDefinition;
import io.maestro3.schedule.engine.interfaces.IDbScheduleJobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.job.Job;
import team.syndicate.management.service.IJobService;

import java.util.Date;
import java.util.Set;

@Service
public class DbScheduleJobService implements IDbScheduleJobService<Object> {

    private final IJobService jobService;

    @Autowired
    public DbScheduleJobService(IJobService jobService) {
        this.jobService = jobService;
    }

    @Override
    public IJob<Object> getJobById(final String jobId) {
        return jobService.findById(jobId).orElse(null);
    }

    @Override
    public void dropJob(final String jobId) {
        jobService.delete(jobId);
    }

    @Override
    public void updateJobData(final String jobId, final Object data) {
        jobService.updateData(jobId, data);
    }

    @Override
    public <DATA> IJob<Object> addPostponedJob(final IJobDefinition<DATA> jobDefinition, final DATA data, final Date date) {
        return jobService.addPostponedJob(jobDefinition, data, date);
    }

    @Override
    public <DATA> IJob<Object> getJobByTypeAndNextRun(final IJobDefinition<DATA> jobDefinition, final Date date) {
        return jobService.findByTypeAndNextRun(jobDefinition.getProcessorType(), date).orElse(null);
    }

    @Override
    public int deleteExecutedJobs(final int daysInterval) {
        return (int) jobService.clearExecutedJobs(daysInterval);
    }

    @Override
    public IJob<Object> getNextJobForRun(final Set<String> processorTypes,
                                         final boolean excludeTypes,
                                         final boolean sortByPriority) {
        return jobService.findNextJobForRun(processorTypes, excludeTypes, sortByPriority).orElse(null);
    }

    @Override
    public void saveJob(IJob<Object> iJob) {
        if (iJob instanceof Job job) {
            jobService.save(job);
        } else {
            throw new IllegalArgumentException();
        }
    }
}
