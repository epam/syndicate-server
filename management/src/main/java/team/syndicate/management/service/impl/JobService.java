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

import io.maestro3.job.engine.model.IJob;
import io.maestro3.job.engine.model.IJobDefinition;
import io.maestro3.job.engine.model.JobStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.dao.repository.IJobDao;
import team.syndicate.entity.db.job.Job;
import team.syndicate.management.service.IJobService;
import team.syndicate.utils.Asserts;
import team.syndicate.utils.JsonUtils;

import java.util.Collections;
import java.util.Date;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class JobService implements IJobService {

    private static final Set<JobStatus> AWAITING_STATUSES = Set.of(JobStatus.PENDING, JobStatus.POSTPONED);
    private static final Set<String> AWAITING_STATUS_NAMES = AWAITING_STATUSES.stream().map(Enum::name).collect(Collectors.toSet());

    private final IJobDao jobDao;

    @Autowired
    public JobService(IJobDao jobDao) {
        this.jobDao = jobDao;
    }

    @Override
    public void save(final Job job) {
        Asserts.notNull(job, "job");
        jobDao.save(job);
    }

    @Override
    public Optional<Job> findById(final String jobId) {
        Asserts.notBlank(jobId, "jobId");
        return jobDao.findById(jobId);
    }

    @Override
    public void delete(final String jobId) {
        Asserts.notBlank(jobId, "jobId");
        jobDao.delete(jobId);
    }

    @Override
    public void updateData(final String jobId, final Object data) {
        Asserts.notBlank(jobId, "jobId");
        final String jsonData = JsonUtils.convertToJson(data);
        jobDao.update(jobId, Collections.singletonMap(Job.Fields.DATA, jsonData));
    }

    @Override
    public <DATA> Job addPostponedJob(final IJobDefinition<DATA> jobDefinition, final DATA data, final Date date) {
        return this.addPostponedJob(jobDefinition, data, date, IJob.DEFAULT_PRIORITY_VALUE);
    }

    @Override
    public <DATA> Job addPostponedJob(final IJobDefinition<DATA> jobDefinition, final DATA data, final Date date, final int priority) {
        Asserts.notNull(jobDefinition, "jobDefinition");
        Asserts.notNull(date, "date");

        final String jsonData = JsonUtils.convertToJson(data);
        final Job job = new Job();
        job.setData(jsonData);
        job.setDate(date);
        job.setType(jobDefinition.getProcessorType());
        job.setStatus(JobStatus.POSTPONED);
        job.setPriority(priority);
        jobDao.save(job);
        return job;
    }

    @Override
    public Optional<Job> findByTypeAndNextRun(final String type, final Date nextRun) {
        Asserts.notBlank(type, "type");
        Asserts.notNull(nextRun, "nextRun");
        return jobDao.findByTypeAndDate(type, nextRun, AWAITING_STATUS_NAMES);
    }

    @Override
    public long clearExecutedJobs(final int daysInterval) {
        final Date startDate = new Date(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(daysInterval));
        return jobDao.clearJobs(startDate, Collections.singleton(JobStatus.SUCCESS.name()));
    }

    @Override
    public Optional<Job> findNextJobForRun(Set<String> processorTypes, boolean excludeTypes, boolean sortByPriority) {
        Asserts.notEmpty(processorTypes, "processorTypes");
        return jobDao.findNextJobForRun(processorTypes, excludeTypes, AWAITING_STATUS_NAMES, sortByPriority, JobStatus.PROCESSING.name());
    }
}
