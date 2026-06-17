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

package team.syndicate.dao.repository;

import team.syndicate.entity.db.job.Job;

import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface IJobDao {
    Optional<Job> findById(String jobId);

    void delete(String jobId);

    void update(String jobId, Map<String, Object> fieldsToUpdate);

    Job save(Job job);

    Optional<Job> findByTypeAndDate(String type, Date date, Set<String> statuses);

    long clearJobs(Date startDate, Set<String> statuses);

    Optional<Job> findNextJobForRun(Set<String> processorTypes, boolean excludeTypes,
                                    Set<String> statuses, boolean sortByPriority,
                                    String processingStatus);
}
