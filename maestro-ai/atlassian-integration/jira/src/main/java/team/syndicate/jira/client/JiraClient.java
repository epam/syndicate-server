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

package team.syndicate.jira.client;

import com.fasterxml.jackson.core.type.TypeReference;
import team.syndicate.core.model.AssignableUser;
import team.syndicate.core.model.CreateTicketResponse;
import team.syndicate.core.model.IssueDto;
import team.syndicate.core.model.Transition;
import team.syndicate.jira.model.AddCommentRequest;
import team.syndicate.jira.model.AssignIssueRequest;
import team.syndicate.jira.model.AvailableTransitionsResponse;
import team.syndicate.jira.model.ComponentResponse;
import team.syndicate.jira.model.CreateComponentRequest;
import team.syndicate.jira.model.CreateIssueRequest;
import team.syndicate.jira.model.LabelUpdateRequest;
import team.syndicate.jira.model.ResolveIssueRequest;
import team.syndicate.jira.model.TransitionRequest;
import team.syndicate.jira.model.UpdateIssueRequest;
import team.syndicate.jira.model.UserResponse;
import team.syndicate.utils.JsonUtils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;

public class JiraClient {
    private static final TypeReference<List<AssignableUser>> ASSIGNABLE_USERS_REF = new TypeReference<>() {
    };
    private static final TypeReference<List<IssueDto>> LIST_ISSUES = new TypeReference<>() {
    };

    private final String jiraUrl;
    private final String authHeader;
    private final HttpClient httpClient;

    public JiraClient(String jiraUrl, String username, String apiToken) {
        this.jiraUrl = jiraUrl;
        this.authHeader = "Basic " + Base64.getEncoder()
                .encodeToString((username + ":" + apiToken).getBytes(StandardCharsets.UTF_8));
        this.httpClient = HttpClient.newHttpClient();
    }

    public CreateTicketResponse createIssue(CreateIssueRequest request) {
        String url = jiraUrl + "/rest/api/2/issue";
        String resp = sendPostRequest(url, request);
        return JsonUtils.parseJson(resp, CreateTicketResponse.class);
    }

    /**
     * Update an issue's fields (summary, description, etc.)
     */
    public void updateIssue(String ticketKey, UpdateIssueRequest request) {
        String url = jiraUrl + "/rest/api/2/issue/" + ticketKey;
        sendPutRequest(url, request);
    }

    /**
     * Change issue status (transition to Done, In Progress, etc.)
     */
    public void transitionIssue(String ticketKey, TransitionRequest request) {
        String url = jiraUrl + "/rest/api/2/issue/" + ticketKey + "/transitions";
        sendPostRequest(url, request);
    }

    public void assignIssue(String ticketKey, AssignIssueRequest request) {
        String url = jiraUrl + "/rest/api/2/issue/" + ticketKey + "/assignee";
        sendPutRequest(url, request);
    }

    public void assignIssue(String issueKey, String email) {
        String url = jiraUrl + "/rest/api/2/issue/" + issueKey + "/assignee";
        String requestBody = "{ \"name\": \"" + email + "\" }";

        try {
            sendPutRequest(url, requestBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to assign issue: " + e.getMessage(), e);
        }
    }


    public ComponentResponse getComponentByName(String projectKey, String componentName) {
        String url = jiraUrl + "/rest/api/2/project/" + projectKey + "/components";
        String responseJson = sendGetRequest(url);
        try {
            ComponentResponse[] components = JsonUtils.parseJson(responseJson, ComponentResponse[].class);

            return Arrays.stream(components)
                    .filter(c -> c.getName().equalsIgnoreCase(componentName))
                    .findFirst()
                    .orElse(null);

        } catch (Exception e) {
            throw new RuntimeException("Failed to get components for project " + projectKey + ": " + e.getMessage(), e);
        }
    }

    public ComponentResponse createComponent(String projectKey, String componentName) {
        String url = jiraUrl + "/rest/api/2/component";

        CreateComponentRequest requestBody = new CreateComponentRequest(componentName, projectKey);

        try {
            String json = JsonUtils.convertToJson(requestBody);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", authHeader)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            int statusCode = response.statusCode();
            if (statusCode != 201) {
                throw new RuntimeException("Failed to create component. Status " + statusCode);
            }

            return JsonUtils.parseJson(response.body(), ComponentResponse.class);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Failed to create component: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create component: " + e.getMessage(), e);
        }
    }

    public void updateIssueComponents(String issueKey, List<String> componentIds) {
        String url = jiraUrl + "/rest/api/2/issue/" + issueKey;

        try {
            List<Map<String, String>> components = componentIds.stream()
                    .map(id -> Map.of("id", id))
                    .toList();
            String requestBody = JsonUtils.convertToJson(Map.of("fields", Map.of("components", components)));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", authHeader)
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            int statusCode = response.statusCode();
            if (statusCode != 204) {
                throw new RuntimeException("Failed to update issue components. Status - " + statusCode);
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Failed to update components for issue " + issueKey + ": " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update components for issue " + issueKey + ": " + e.getMessage(), e);
        }
    }

    public void updateLabels(String ticketKey, LabelUpdateRequest request) {
        String url = jiraUrl + "/rest/api/2/issue/" + ticketKey;
        sendPutRequest(url, request);
    }

    public void updateIssueDescription(String ticketKey, String newDescription) {
        String url = jiraUrl + "/rest/api/2/issue/" + ticketKey;
        try {
            sendPutRequest(url, Map.of(
                    "fields", Map.of("description", newDescription)
            ));
        } catch (Exception e) {
            throw new RuntimeException("Error updating description for issue " + ticketKey + ": " + e.getMessage(), e);
        }
    }

    /**
     * Resolve an issue with a resolution (e.g., "Fixed", "Won't Fix")
     */
    public void resolveIssue(String ticketKey, ResolveIssueRequest request) {
        String url = jiraUrl + "/rest/api/2/issue/" + ticketKey;
        sendPutRequest(url, request);
    }

    public List<IssueDto> listIssues(String projectKey) {
        String url = jiraUrl + "/rest/api/2/search?jql=project=" + projectKey;
        String responseJson = sendGetRequest(url);

        return JsonUtils.parseJson(responseJson, LIST_ISSUES);
    }

    public IssueDto getIssue(String issueKey) {
        String url = jiraUrl + "/rest/api/2/issue/" + issueKey;
        String responseJson = sendGetRequest(url);

        return JsonUtils.parseJson(responseJson, IssueDto.class);
    }

    public List<AssignableUser> getAssignableUsers(String issueKey) {
        String url = jiraUrl + "/rest/api/2/user/assignable/search?issueKey=" + issueKey;
        String responseJson = sendGetRequest(url);

        return JsonUtils.parseJson(responseJson, ASSIGNABLE_USERS_REF);
    }

    public void deleteIssue(String issueKey) {
        String url = jiraUrl + "/rest/api/2/issue/" + issueKey;

        try {
            sendDeleteRequest(url);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete issue: " + e.getMessage(), e);
        }
    }

    /**
     * Get available status transitions for an issue
     */
    public List<Transition> getTransitions(String issueKey) {
        String url = jiraUrl + "/rest/api/2/issue/" + issueKey + "/transitions";
        String responseJson = sendGetRequest(url);

        try {
            AvailableTransitionsResponse response = JsonUtils.parseJson(responseJson, AvailableTransitionsResponse.class);
            return response.getTransitions();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch available transitions: " + e.getMessage(), e);
        }
    }

    public String getAccountIdByEmail(String userName) {
        String url = jiraUrl + "/rest/api/2/user/search?username=" + userName;
        String responseJson = sendGetRequest(url);

        try {
            List<UserResponse> responses = JsonUtils.parseJson(responseJson, new TypeReference<>() {
            });

            if (responses.isEmpty()) {
                throw new RuntimeException("No Jira user found for email: " + userName);
            }
            return responses.get(0).getKey();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch accountId: " + e.getMessage(), e);
        }
    }

    public void addCommentToIssue(String issueKey, String comment) {
        String url = jiraUrl + "/rest/api/2/issue/" + issueKey + "/comment";
        AddCommentRequest requestBody = new AddCommentRequest(comment);

        try {
            String json = JsonUtils.convertToJson(requestBody);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", authHeader)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            int statusCode = response.statusCode();
            if (statusCode != 201) {
                throw new RuntimeException("Failed to add comment. Status - " + statusCode);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Error adding comment to issue: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error adding comment to issue: " + e.getMessage(), e);
        }
    }

    public void setSpentTime(String issueKey, Double hours, String comment) {
        String url = jiraUrl + "/rest/api/2/issue/" + issueKey + "/worklog";
        try {
            String requestBody = JsonUtils.convertToJson(Map.of(
                "timeSpent", hours + "h",
                "comment", comment
            ));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", authHeader)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int statusCode = response.statusCode();
            if (statusCode != 201) {
                throw new RuntimeException("Failed to set spent time. Status " + statusCode);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Failed to set spent time: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set spent time: " + e.getMessage(), e);
        }
    }

    private void sendPutRequest(String url, String jsonBody) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", authHeader)
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            int statusCode = response.statusCode();
            if (statusCode != 204) {  // 204 = Success in Jira
                throw new RuntimeException("Failed to assign issue. Status: " + statusCode);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("HTTP PUT request failed: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("HTTP PUT request failed: " + e.getMessage(), e);
        }
    }


    private void sendDeleteRequest(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", authHeader)
                    .header("Accept", "application/json")
                    .DELETE()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            int statusCode = response.statusCode();
            if (statusCode != 204) {  // 204 means success in Jira API
                throw new RuntimeException("Failed to delete issue. Staus: " + statusCode);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("HTTP DELETE request failed: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("HTTP DELETE request failed: " + e.getMessage(), e);
        }
    }

    private String sendPostRequest(String url, Object requestObject) {
        try {
            String requestBody = JsonUtils.convertToJson(requestObject);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", authHeader)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            return sendRequest(request);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to send POST request: " + e.getMessage(), e);
        }
    }

    private void sendPutRequest(String url, Object requestObject) {
        try {
            String requestBody = JsonUtils.convertToJson(requestObject);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", authHeader)
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            sendRequest(request);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to send PUT request: " + e.getMessage(), e);
        }
    }

    private String sendGetRequest(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", authHeader)
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            return sendRequest(request);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to send GET request: " + e.getMessage(), e);
        }
    }

    private String sendRequest(HttpRequest request) {
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new RuntimeException("Request failed: " + response.statusCode());
            }

            return response.body();
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new RuntimeException("HTTP request failed: " + e.getMessage(), e);
        }
    }
}
