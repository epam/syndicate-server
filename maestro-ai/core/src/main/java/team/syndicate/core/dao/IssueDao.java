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

import com.mongodb.client.result.UpdateResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.dao.mongodb.BaseDao;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */
@Component
public class IssueDao extends BaseDao<Issue> {

    @Autowired
    public IssueDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, Issue.class);
    }

    public Collection<Issue> findUndoneIssue() {
        return super.find(Query.query(Criteria.where("status").ne(IssueStatus.DONE.name())));
    }

    public Collection<Issue> findUserIssue(String name) {
        return super.find(Query.query(Criteria.where("creator.name").is(name)));
    }

    public Optional<Issue> findBySupportThread(String threadId) {
        return super.findOne(Query.query(Criteria.where("supportTreadId").is(threadId)));
    }

    public Optional<Issue> findByRequestThread(String threadId) {
        return super.findOne(Query.query(Criteria.where("requestTreadId").is(threadId)));
    }

    public Collection<Issue> findAssignedIssue(String name) {
        return super.find(Query.query(Criteria.where("assigned.name").is(name)));
    }

    public void updateSupportTreadId(String issueId, String threadId) {
        super.updateFirst(Query.query(Criteria.where("id").is(issueId)), Update.update("supportTreadId", threadId));
    }

    public void updateStatus(String issueId, IssueStatus status) {
        super.updateFirst(Query.query(Criteria.where("id").is(issueId)), Update.update("status", status));
    }

    public void updateWizardId(String issueId, String wizardId) {
        super.updateFirst(Query.query(Criteria.where("id").is(issueId)), Update.update("wizardId", wizardId));
    }

    public void updateChatMode(String threadId, boolean enable) {
        super.updateFirst(Query.query(Criteria.where("supportTreadId").is(threadId)), Update.update("chatMode", enable));
    }

    public Collection<Issue> findIssuesForDateRange(long from, long to) {
        return super.find(Query.query(Criteria.where("creationTime").gte(from).lte(to)));
    }

    public boolean markIssueProcessing(String issueId) {
        return updateProcessing(true, issueId, false);
    }

    public boolean markIssueNotProcessing(String issueId) {
        return updateProcessing(false, issueId, true);
    }

    private boolean updateProcessing(boolean value, String issueId, boolean value1) {
        Update update = Update.update("processing", value);
        Query query = Query.query(Criteria.where("id").is(issueId).andOperator(
                new Criteria().orOperator(
                        Criteria.where("processing").is(value1),
                        Criteria.where("processing").exists(false))));
        UpdateResult updateResult = super.updateFirst(query, update);
        return updateResult.getModifiedCount() == 1;
    }

    /**
     * Finds issues that have any of the given related message IDs in their relatedMessages field.
     * @param messageIds Set of message IDs to search for
     * @return Collection of matching Issue objects
     */
    public Collection<Issue> findByRelatedMessages(Set<String> messageIds) {
        if (messageIds == null || messageIds.isEmpty()) {
            return List.of();
        }
        Criteria criteria = Criteria.where("relatedMessages").in(messageIds);
        return super.find(Query.query(criteria));
    }
}
