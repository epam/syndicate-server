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
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.ICourseDao;
import team.syndicate.entity.db.course.Course;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Component
public class CourseDao extends BaseDao<Course> implements ICourseDao {

    @Autowired
    public CourseDao(@Qualifier("epMongoTemplate") MongoTemplate mongoTemplate) {
        super(mongoTemplate, Course.class);
    }

    @Override
    public Optional<Course> findByCourseId(String id) {
        Criteria searchCriteria = Criteria.where(Course.Fields.COURSE_ID).is(id);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public List<Course> findCoursesByIds(Collection<String> ids) {
        Criteria criteria = Criteria.where(Course.Fields.COURSE_ID).in(ids);
        Query query = Query.query(criteria);
        return new ArrayList<>(find(query));
    }

}
