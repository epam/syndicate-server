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

package team.syndicate.jira.service;


import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.model.AssignableUser;
import team.syndicate.core.model.CreateTicketResponse;
import team.syndicate.core.model.IssueDto;
import team.syndicate.core.model.Transition;
import team.syndicate.core.service.ITicketService;
import team.syndicate.core.utils.RetryUtils;
import team.syndicate.jira.client.JiraClient;
import team.syndicate.jira.model.AssignIssueRequest;
import team.syndicate.jira.model.ComponentResponse;
import team.syndicate.jira.model.CreateIssueRequest;
import team.syndicate.jira.model.LabelUpdateRequest;
import team.syndicate.jira.model.ResolveIssueRequest;
import team.syndicate.jira.model.TransitionRequest;
import team.syndicate.jira.model.UpdateIssueRequest;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.utils.CollectionUtils;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
public class JiraService implements ITicketService {
    private static final Logger LOG = LoggerFactory.getLogger(JiraService.class);
    private static final Cache<String, List<Transition>> CACHE = CacheBuilder.newBuilder()
            .expireAfterWrite(Duration.ofHours(1))
            .maximumSize(100)
            .build();

    private final JiraClient jiraClient;
    private final ISettingService service;

    @Autowired
    public JiraService(JiraClient jiraClient, ISettingService service) {
        this.jiraClient = jiraClient;
        this.service = service;
    }

    @Override
    public CreateTicketResponse createIssue(String projectKey, String summary, String description,
                                            String issueType, String priority) {
        CreateIssueRequest request = new CreateIssueRequest(projectKey, summary, description, issueType, priority);
        return jiraClient.createIssue(request);
    }

    @Override
    public void updateIssue(String issueKey, Map<String, Object> updates) {
        UpdateIssueRequest request = new UpdateIssueRequest(updates);
        jiraClient.updateIssue(issueKey, request);
    }

    @Override
    public void transitionIssue(String issueKey, int transitionId, String resolution) {
        TransitionRequest request = new TransitionRequest(transitionId, resolution);
        jiraClient.transitionIssue(issueKey, request);
    }

    @Override
    public void transitionIssue(String issueKey, String name, String resolution) {
        try {
            List<Transition> transitions = CACHE.get(issueKey, () -> getTransitions(issueKey));
            Transition transition = transitions.stream()
                    .filter(t -> t.getName().equals(name))
                    .findFirst()
                    .orElse(null);
            if (transition == null) {
                LOG.error("Failed to get transition by name {}. Available transitions {}", name,
                        transitions.stream()
                                .map(Transition::getName)
                                .collect(Collectors.joining(", ", "[", "]")));
                return;
            }
            TransitionRequest request = new TransitionRequest(Integer.parseInt(transition.getId()), resolution);
            jiraClient.transitionIssue(issueKey, request);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void assignIssue(String issueKey, String accountId) {
        AssignIssueRequest request = new AssignIssueRequest(accountId);
        jiraClient.assignIssue(issueKey, request);
    }

    @Override
    public void assignIssueByEmail(String issueKey, String email) {
        jiraClient.assignIssue(issueKey, email);
    }

    @Override
    public void setLabels(String issueKey, List<String> labels) {
        LabelUpdateRequest request = LabelUpdateRequest.setRequest(labels);
        jiraClient.updateLabels(issueKey, request);
    }

    @Override
    public void addLabels(String issueKey, List<String> labels) {
        LabelUpdateRequest request = LabelUpdateRequest.addRequest(labels);
        jiraClient.updateLabels(issueKey, request);
    }

    @Override
    public void removeLabels(String issueKey, List<String> labels) {
        LabelUpdateRequest request = LabelUpdateRequest.removeRequest(labels);
        jiraClient.updateLabels(issueKey, request);
    }

    @Override
    public void updateDescription(String issueKey, String newDescription) {
        jiraClient.updateIssueDescription(issueKey, newDescription);
    }

    @Override
    public void resolveIssue(String issueKey, String resolution) {
        ResolveIssueRequest request = new ResolveIssueRequest(resolution);
        jiraClient.resolveIssue(issueKey, request);
    }

    @Override
    public void ensureComponentExistsAndAssignToIssue(String projectKey, String componentName, String issueKey) {
        ComponentResponse component = jiraClient.getComponentByName(projectKey, componentName);
        if (component == null) {
            LOG.trace("Component '{}' not found in project {}. Creating...", componentName, projectKey);
            component = jiraClient.createComponent(projectKey, componentName);
        } else {
            LOG.trace("Component '{}' already exists with ID: {}", componentName, component.getId());
        }
        jiraClient.updateIssueComponents(issueKey, List.of(component.getId()));
        LOG.trace("Assigned component '{}' to issue {}", componentName, issueKey);
    }

    @Override
    public List<Transition> getTransitions(String issueKey) {
        return RetryUtils.withRetry(() -> {
            List<Transition> transitions = jiraClient.getTransitions(issueKey);
            if (CollectionUtils.isEmpty(transitions)) {
                throw new RuntimeException("Failed to get available transitions");
            }
            return transitions;
        });
    }

    @Override
    public List<IssueDto> listIssues(String project) {
        return jiraClient.listIssues(project);
    }

    @Override
    public void addCommentToIssue(String issueKey, String comment) {
        jiraClient.addCommentToIssue(issueKey, comment);
    }

    @Override
    public IssueDto getIssue(String issue) {
        return jiraClient.getIssue(issue);
    }

    @Override
    public void deleteIssue(String issueKey) {
        jiraClient.deleteIssue(issueKey);
    }

    @Override
    public List<AssignableUser> getAssignableUsers(String issueKey) {
        return jiraClient.getAssignableUsers(issueKey);
    }

    @Override
    public boolean isEnabled() {
        Optional<Boolean> value = service.getValue(SettingConstants.JIRA_ENABLED);
        return value.orElse(false);
    }

    @Override
    public void setSpentTime(String issueKey, Double hours, String comment) {
        jiraClient.setSpentTime(issueKey, hours, comment);
    }
}