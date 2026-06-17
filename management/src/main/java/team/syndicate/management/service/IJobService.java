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

import io.maestro3.job.engine.model.IJobDefinition;
import team.syndicate.entity.db.job.Job;

import java.util.Date;
import java.util.Optional;
import java.util.Set;

public interface IJobService {
    void save(Job job);

    Optional<Job> findById(String jobId);

    void delete(String jobId);

    void updateData(String jobId, Object data);

    <DATA> Job addPostponedJob(IJobDefinition<DATA> jobDefinition, DATA data, Date date);

    <DATA> Job addPostponedJob(IJobDefinition<DATA> jobDefinition, DATA data, Date date, int priority);

    Optional<Job> findByTypeAndNextRun(String type, Date nextRun);

    long clearExecutedJobs(int daysInterval);

    Optional<Job> findNextJobForRun(Set<String> processorTypes, boolean excludeTypes, boolean sortByPriority);
}
