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

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.CompoundIndexDefinition;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.CriteriaDefinition;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.IScheduleDao;
import team.syndicate.entity.db.schedule.Schedule;
import team.syndicate.entity.db.schedule.ScheduleResourceDescriptor;
import team.syndicate.entity.db.schedule.ScheduleTaskDescriptor;
import team.syndicate.entity.schedule.ScheduleSearchCriteria;
import team.syndicate.utils.StringUtils;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
public class ScheduleDao extends BaseDao<Schedule> implements IScheduleDao {

    @Autowired
    public ScheduleDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, Schedule.class);
        ensureIndexes(new CompoundIndexDefinition(new Document().append(Schedule.Fields.TENANT_NAME, 1)
                .append(Schedule.Fields.NAME, 1)));
    }

    @Override
    public void delete(String tenantName, String scheduleName) {
        final CriteriaDefinition searchCriteria = Criteria.where(Schedule.Fields.TENANT_NAME).is(tenantName.toUpperCase())
                .and(Schedule.Fields.NAME).is(scheduleName);
        super.remove(Query.query(searchCriteria));
    }

    @Override
    public Optional<Schedule> find(final String tenantName, final String scheduleName) {
        final Criteria searchCriteria = Criteria.where(Schedule.Fields.TENANT_NAME).is(tenantName.toUpperCase())
                .and(Schedule.Fields.NAME).is(scheduleName);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public Collection<Schedule> findByTenantNameAndRegionName(String tenantName, String regionName) {
        final Criteria searchCriteria = Criteria.where(Schedule.Fields.TENANT_NAME).is(tenantName.toUpperCase())
                .and(Schedule.Fields.REGION_NAME).is(regionName.toUpperCase());
        return super.find(Query.query(searchCriteria));
    }

    @Override
    public Collection<Schedule> getPossiblyOverriddenSchedules(final String tenantName,
                                                               final String regionName,
                                                               final String resourceType,
                                                               final Set<String> mostPrioritizedScheduleTypes) {
        final Criteria searchCriteria = Criteria.where(Schedule.Fields.TENANT_NAME).is(tenantName.toUpperCase())
                .and(Schedule.Fields.REGION_NAME).is(regionName.toUpperCase())
                .and(concatenateNestedField(Schedule.Fields.TASK_DESCRIPTOR, ScheduleTaskDescriptor.Fields.TASK_TYPE)).ne(ScheduleTaskDescriptor.ScheduleTaskType.PERIODICAL)
                .and(Schedule.Fields.EXECUTION_JOB_ID).exists(false)
                .and(Schedule.Fields.TYPE).nin(mostPrioritizedScheduleTypes)
                .and(concatenateNestedField(Schedule.Fields.RESOURCE_DESCRIPTOR, ScheduleResourceDescriptor.Fields.RESOURCE_TYPE)).is(resourceType);
        return super.find(Query.query(searchCriteria));
    }

    @Override
    public Collection<Schedule> getPotentialSchedulesToOverride(final Map<String, Set<String>> locationsMap,
                                                                final Set<String> mostPrioritizedScheduleTypes) {
        final Criteria searchCriteria = Criteria.where(concatenateNestedField(Schedule.Fields.TASK_DESCRIPTOR, ScheduleTaskDescriptor.Fields.TASK_TYPE))
                .ne(ScheduleTaskDescriptor.ScheduleTaskType.PERIODICAL)
                .and(Schedule.Fields.EXECUTION_JOB_ID).exists(true)
                .and(Schedule.Fields.TYPE).nin(mostPrioritizedScheduleTypes)
                .orOperator(locationsMap.entrySet().stream()
                        .flatMap(entry -> entry.getValue().stream()
                                .map(regionName -> Criteria.where(Schedule.Fields.TENANT_NAME).is(entry.getKey().toUpperCase())
                                        .and(Schedule.Fields.REGION_NAME).is(regionName.toUpperCase())))
                        .toArray(Criteria[]::new));
        return super.find(Query.query(searchCriteria));
    }

    @Override
    public void updateSchedule(final String scheduleId, final Map<String, Object> fieldsToUpdate) {
        final Criteria searchCriteria = Criteria.where(Schedule.Fields.ID).is(scheduleId);
        final Update update = new Update();
        fieldsToUpdate.forEach(update::set);
        super.updateFirst(Query.query(searchCriteria), update);
    }

    @Override
    public Collection<Schedule> find(final String tenantName, final ScheduleSearchCriteria searchCriteria) {
        final Criteria criteria = Criteria.where(Schedule.Fields.TENANT_NAME).is(tenantName.toUpperCase());
        if (StringUtils.isNotBlank(searchCriteria.getRegionName())) {
            criteria.and(Schedule.Fields.REGION_NAME).is(searchCriteria.getRegionName().toUpperCase());
        }
        if (searchCriteria.getScheduleType() != null) {
            criteria.and(Schedule.Fields.TYPE).is(searchCriteria.getScheduleType());
        }
        return super.find(Query.query(criteria));
    }
}
