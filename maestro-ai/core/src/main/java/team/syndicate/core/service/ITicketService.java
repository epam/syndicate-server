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

package team.syndicate.core.service;


import team.syndicate.core.model.AssignableUser;
import team.syndicate.core.model.CreateTicketResponse;
import team.syndicate.core.model.IssueDto;
import team.syndicate.core.model.Transition;

import java.util.List;
import java.util.Map;

/**
 * @author Serhii Akhmetshin
 * Created: 12/02/2025
 */
public interface ITicketService {
    CreateTicketResponse createIssue(String projectKey, String summary, String description, String issueType, String priority);

    void updateIssue(String issueKey, Map<String, Object> updates);

    void transitionIssue(String issueKey, int transitionId, String resolution);

    void transitionIssue(String issueKey, String name, String resolution);

    void assignIssue(String issueKey, String accountId);

    void assignIssueByEmail(String issueKey, String email);

    void setLabels(String issueKey, List<String> labels);

    void addLabels(String issueKey, List<String> labels);

    void removeLabels(String issueKey, List<String> labels);

    void updateDescription(String issueKey, String newDescription);

    void resolveIssue(String issueKey, String resolution);

    void ensureComponentExistsAndAssignToIssue(String projectKey, String componentName, String issueKey);

    List<Transition> getTransitions(String issueKey);

    List<IssueDto> listIssues(String project);

    void addCommentToIssue(String issueKey, String comment);

    IssueDto getIssue(String issue);

    void deleteIssue(String issueKey);

    List<AssignableUser> getAssignableUsers(String issueKey);

    boolean isEnabled();

    void setSpentTime(String issueKey, Double hours, String comment);
}
