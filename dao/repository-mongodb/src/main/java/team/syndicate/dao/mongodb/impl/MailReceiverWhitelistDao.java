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
import org.springframework.data.mongodb.core.query.CriteriaDefinition;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseReadOnlyDao;
import team.syndicate.dao.repository.IMailReceiverWhitelistDao;
import team.syndicate.entity.db.reporting.MailReceiver;

import java.util.Collection;

@Component
public class MailReceiverWhitelistDao extends BaseReadOnlyDao<MailReceiver> implements IMailReceiverWhitelistDao {

    @Autowired
    public MailReceiverWhitelistDao(@Qualifier("epMongoTemplate") MongoTemplate mongoTemplate) {
        super(mongoTemplate, MailReceiver.class);
    }

    @Override
    public long count(final Collection<String> emails) {
        final CriteriaDefinition searchCriteria = Criteria.where(MailReceiver.Fields.EMAIL).in(emails);
        return super.count(Query.query(searchCriteria));
    }
}
