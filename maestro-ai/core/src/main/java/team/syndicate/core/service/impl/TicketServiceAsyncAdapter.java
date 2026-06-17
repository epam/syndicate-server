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

package team.syndicate.core.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import team.syndicate.core.model.AssignableUser;
import team.syndicate.core.model.CreateTicketResponse;
import team.syndicate.core.model.IssueDto;
import team.syndicate.core.model.Transition;
import team.syndicate.core.service.ITicketService;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * @author Serhii Akhmetshin
 * Created: 19/02/2025
 */
public class TicketServiceAsyncAdapter implements ITicketService {
    private static final Logger LOG = LoggerFactory.getLogger(TicketServiceAsyncAdapter.class);
    private final ReceiveTicketAsyncHelper ticketAsyncHelper;

    public TicketServiceAsyncAdapter(ReceiveTicketAsyncHelper ticketAsyncHelper) {
        this.ticketAsyncHelper = ticketAsyncHelper;
    }

    @Override
    public void updateIssue(String issueKey, Map<String, Object> updates) {
        ticketAsyncHelper.updateIssue(issueKey, updates);
    }

    @Override
    public void transitionIssue(String issueKey, int transitionId, String resolution) {
        ticketAsyncHelper.transitionIssue(issueKey, transitionId, resolution);
    }

    @Override
    public void transitionIssue(String issueKey, String name, String resolution) {
        ticketAsyncHelper.transitionIssue(issueKey, name, resolution);
    }

    @Override
    public void assignIssue(String issueKey, String accountId) {
        ticketAsyncHelper.assignIssue(issueKey, accountId);
    }

    @Override
    public void assignIssueByEmail(String issueKey, String email) {
        ticketAsyncHelper.assignIssueByEmail(issueKey, email);
    }

    @Override
    public void setLabels(String issueKey, List<String> labels) {
        ticketAsyncHelper.setLabels(issueKey, labels);
    }

    @Override
    public void addLabels(String issueKey, List<String> labels) {
        ticketAsyncHelper.addLabels(issueKey, labels);
    }

    @Override
    public void removeLabels(String issueKey, List<String> labels) {
        ticketAsyncHelper.removeLabels(issueKey, labels);
    }

    @Override
    public void updateDescription(String issueKey, String newDescription) {
        ticketAsyncHelper.updateDescription(issueKey, newDescription);
    }

    @Override
    public void resolveIssue(String issueKey, String resolution) {
        ticketAsyncHelper.resolveIssue(issueKey, resolution);
    }

    @Override
    public void ensureComponentExistsAndAssignToIssue(String projectKey, String componentName, String issueKey) {
        ticketAsyncHelper.updateComponentIssue(projectKey, issueKey, componentName);
    }

    @Override
    public void addCommentToIssue(String issueKey, String comment) {
        ticketAsyncHelper.addCommentToIssue(issueKey, comment);
    }

    @Override
    public void deleteIssue(String issueKey) {
        ticketAsyncHelper.deleteIssue(issueKey);
    }

    @Override
    public CreateTicketResponse createIssue(String projectKey, String summary, String description, String issueType, String priority) {
        return wrap(ticketAsyncHelper.createIssue(projectKey, summary, description, issueType, priority), "Failed to create issue");
    }

    @Override
    public List<Transition> getTransitions(String issueKey) {
        return wrap(ticketAsyncHelper.getTransitions(issueKey), "Failed to get transitions");
    }

    @Override
    public List<IssueDto> listIssues(String project) {
        return wrap(ticketAsyncHelper.listIssues(project), "Failed to list issues");
    }

    @Override
    public IssueDto getIssue(String issue) {
        return wrap(ticketAsyncHelper.getIssue(issue), "Failed to get issue");
    }

    @Override
    public List<AssignableUser> getAssignableUsers(String issueKey) {
        return wrap(ticketAsyncHelper.getAssignableUsers(issueKey), "Failed to get assignable users");
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(wrap(ticketAsyncHelper.isEnabled(), "Failed to get enabled service"));
    }

    @Override
    public void setSpentTime(String issueKey, Double hours, String comment) {
        ticketAsyncHelper.setSpentTime(issueKey, hours, comment);
    }

    private <T> T wrap(CompletableFuture<T> future, String error) {
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.error(error, e);
            return null;
        } catch (ExecutionException e) {
            LOG.error(error, e);
            return null;
        }
    }
}
