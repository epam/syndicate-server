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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import team.syndicate.core.configuration.AiConfiguration;
import team.syndicate.core.model.AssignableUser;
import team.syndicate.core.model.CreateTicketResponse;
import team.syndicate.core.model.IssueDto;
import team.syndicate.core.model.Transition;
import team.syndicate.core.service.ITicketService;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * @author Serhii Akhmetshin
 * Created: 19/02/2025
 */
@Service
@Async(AiConfiguration.ASYNC_EXECUTOR)
public class ReceiveTicketAsyncHelper {
    private ITicketService ticketService;

    @Autowired
    public ReceiveTicketAsyncHelper(ITicketService ticketService) {
        this.ticketService = ticketService;
    }

    //for spring aop
    public ReceiveTicketAsyncHelper() {
    }

    public void updateIssue(String issueKey, Map<String, Object> updates) {
        ticketService.updateIssue(issueKey, updates);
    }

    public void transitionIssue(String issueKey, int transitionId, String resolution) {
        ticketService.transitionIssue(issueKey, transitionId, resolution);
    }

    public void transitionIssue(String issueKey, String name, String resolution) {
        ticketService.transitionIssue(issueKey, name, resolution);
    }

    public void assignIssue(String issueKey, String accountId) {
        ticketService.assignIssue(issueKey, accountId);
    }

    public void assignIssueByEmail(String issueKey, String email) {
        ticketService.assignIssueByEmail(issueKey, email);
    }

    public void setLabels(String issueKey, List<String> labels) {
        ticketService.setLabels(issueKey, labels);
    }

    public void addLabels(String issueKey, List<String> labels) {
        ticketService.addLabels(issueKey, labels);
    }

    public void removeLabels(String issueKey, List<String> labels) {
        ticketService.removeLabels(issueKey, labels);
    }

    public void updateDescription(String issueKey, String newDescription) {
        ticketService.updateDescription(issueKey, newDescription);
    }

    public void resolveIssue(String issueKey, String resolution) {
        ticketService.resolveIssue(issueKey, resolution);
    }

    public void addCommentToIssue(String issueKey, String comment) {
        ticketService.addCommentToIssue(issueKey, comment);
    }

    public void updateComponentIssue(String project, String issue, String component) {
        ticketService.ensureComponentExistsAndAssignToIssue(project, component, issue);
    }

    public void deleteIssue(String issueKey) {
        ticketService.deleteIssue(issueKey);
    }

    public CompletableFuture<CreateTicketResponse> createIssue(String projectKey, String summary, String description, String issueType, String priority) {
        return CompletableFuture.completedFuture(
                ticketService.createIssue(projectKey, summary, description, issueType, priority));
    }

    public CompletableFuture<List<Transition>> getTransitions(String issueKey) {
        return CompletableFuture.completedFuture(
                ticketService.getTransitions(issueKey));
    }

    public CompletableFuture<List<IssueDto>> listIssues(String project) {
        return CompletableFuture.completedFuture(
                ticketService.listIssues(project)
        );
    }

    public CompletableFuture<IssueDto> getIssue(String issue) {
        return CompletableFuture.completedFuture(
                ticketService.getIssue(issue)
        );
    }

    public CompletableFuture<List<AssignableUser>> getAssignableUsers(String issueKey) {
        return CompletableFuture.completedFuture(
                ticketService.getAssignableUsers(issueKey)
        );
    }

    public CompletableFuture<Boolean> isEnabled() {
        return CompletableFuture.completedFuture(
                ticketService.isEnabled()
        );
    }

    public void setSpentTime(String issueKey, Double hours, String comment) {
        ticketService.setSpentTime(issueKey, hours, comment);
    }

}
