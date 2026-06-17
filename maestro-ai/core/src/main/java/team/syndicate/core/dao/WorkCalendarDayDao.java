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

package team.syndicate.core.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import team.syndicate.core.model.WorkCalendarDay;
import team.syndicate.dao.mongodb.BaseDao;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 08/08/2025
 */

@Component
public class WorkCalendarDayDao extends BaseDao<WorkCalendarDay> {

    @Autowired
    public WorkCalendarDayDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, WorkCalendarDay.class);
    }

    public Optional<WorkCalendarDay> findByDate(LocalDate date) {
        return findOne(Query.query(Criteria.where("date").is(date)));
    }

    public Map<LocalDate, Boolean> findOverrides(LocalDate from, LocalDate to) {
        Criteria c = Criteria.where("date").gte(from).lte(to);
        Collection<WorkCalendarDay> list = find(Query.query(c));
        return list.stream()
                .collect(Collectors.toMap(
                        d -> d.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate(),
                        WorkCalendarDay::isWorking));
    }

    public void upsertOverride(LocalDate date, boolean working, String comment) {
        Criteria c = Criteria.where("date").is(date);
        Update update = new Update()
                .set("working", working)
                .set("comment", comment);
        mongoTemplate.upsert(Query.query(c), update, entityClass);
    }

    public long removeOverride(LocalDate date) {
        return remove(Query.query(Criteria.where("date").is(date)));
    }
}
