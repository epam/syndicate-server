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

package team.syndicate.dao.mongodb.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.IJobDao;
import team.syndicate.entity.db.job.Job;

import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
public class JobDao extends BaseDao<Job> implements IJobDao {

    @Autowired
    public JobDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, Job.class);
    }

    @Override
    public void delete(final String jobId) {
        final Criteria searchCriteria = Criteria.where(Job.Fields.ID).is(jobId);
        super.remove(Query.query(searchCriteria));
    }

    @Override
    public void update(final String jobId, final Map<String, Object> fieldsToUpdate) {
        final Criteria searchCriteria = Criteria.where(Job.Fields.ID).is(jobId);
        final Update update = new Update();
        fieldsToUpdate.forEach(update::set);
        super.updateFirst(Query.query(searchCriteria), update);
    }

    @Override
    public Optional<Job> findByTypeAndDate(final String type, final Date date, final Set<String> statuses) {
        final Criteria searchCriteria = Criteria.where(Job.Fields.TYPE).is(type)
                .and(Job.Fields.DATE).is(date)
                .and(Job.Fields.STATUS).in(statuses);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public long clearJobs(final Date startDate, final Set<String> statuses) {
        final Criteria searchCriteria = Criteria.where(Job.Fields.PROCESSED_DATE).lte(startDate)
                .and(Job.Fields.STATUS).in(statuses);
        return super.remove(Query.query(searchCriteria));
    }

    @Override
    public Optional<Job> findNextJobForRun(final Set<String> processorTypes, final boolean excludeTypes,
                                           final Set<String> statuses, final boolean sortByPriority,
                                           final String processingStatus) {
        final Criteria searchCriteria = Criteria.where(Job.Fields.STATUS).in(statuses)
                .and(Job.Fields.DATE).lte(new Date());
        if (excludeTypes) {
            searchCriteria.and(Job.Fields.TYPE).nin(processorTypes);
        } else {
            searchCriteria.and(Job.Fields.TYPE).in(processorTypes);
        }

        final Query query = Query.query(searchCriteria);
        if (sortByPriority) {
            final Sort sort = Sort.by(Sort.Order.desc(Job.Fields.PRIORITY), Sort.Order.asc(Job.Fields.DATE));
            query.with(sort);
        }

        final Update update = new Update().set(Job.Fields.STATUS, processingStatus)
                .set(Job.Fields.STARTED_DATE, new Date())
                .unset(Job.Fields.DATE);
        return super.findAndModify(query, update);
    }
}
