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
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.CriteriaDefinition;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.IUserMailTemplateDao;
import team.syndicate.entity.db.reporting.UserMailTemplate;

import java.util.Collection;
import java.util.Optional;

@Component
public class UserMailTemplateDao extends BaseDao<UserMailTemplate> implements IUserMailTemplateDao {

    @Autowired
    public UserMailTemplateDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, UserMailTemplate.class);
    }

    @Override
    public boolean exists(final String owner, final String notificationId) {
        final CriteriaDefinition searchCriteria = getNotificationIdCriteria(owner, notificationId);
        return super.exists(Query.query(searchCriteria));
    }

    @Override
    public Collection<UserMailTemplate> list(final String owner) {
        return super.find(Query.query(getOwnerCriteria(owner)));
    }

    @Override
    public Optional<UserMailTemplate> find(String owner, String notificationId) {
        final CriteriaDefinition searchCriteria = getNotificationIdCriteria(owner, notificationId);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public void remove(final UserMailTemplate userMailTemplate) {
        final CriteriaDefinition searchCriteria = Criteria.where(UserMailTemplate.Fields.ID).is(userMailTemplate.getId());
        super.remove(Query.query(searchCriteria));
    }

    private static Criteria getNotificationIdCriteria(String owner, String notificationId) {
        return getOwnerCriteria(owner)
                .and(UserMailTemplate.Fields.NOTIFICATION_ID).is(notificationId);
    }

    private static Criteria getOwnerCriteria(final String owner) {
        return Criteria.where(UserMailTemplate.Fields.OWNER).is(owner);
    }
}
