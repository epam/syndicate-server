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

package team.syndicate.jira.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CreateIssueRequest {
    @JsonProperty("fields")
    private Fields fields;

    public CreateIssueRequest(String projectKey, String summary, String description, String issueType, String priority) {
        this.fields = new Fields(projectKey, summary, description, issueType, priority);
    }

    public Fields getFields() {
        return fields;
    }

    private static class Fields {
        @JsonProperty("project")
        private Project project;

        @JsonProperty("summary") //title
        private String summary;

        @JsonProperty("description")
        private String description;

        @JsonProperty("issuetype")
        private IssueType issueType;

        @JsonProperty("priority")
        private PriorityType priority;

        public Fields(String projectKey, String summary, String description, String issueType, String priority) {
            this.project = new Project(projectKey);
            this.summary = summary;
            this.description = description;
            this.issueType = new IssueType(issueType);
            this.priority = new PriorityType(priority);
        }

        public Project getProject() {
            return project;
        }

        public String getSummary() {
            return summary;
        }

        public String getDescription() {
            return description;
        }

        public IssueType getIssueType() {
            return issueType;
        }

        public PriorityType getPriority() {
            return priority;
        }
    }

    private static class Project {
        @JsonProperty("key")
        private String key;

        public Project(String key) {
            this.key = key;
        }

        public String getKey() {
            return key;
        }
    }

    private static class IssueType {
        @JsonProperty("name")
        private String name;

        public IssueType(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    private static class PriorityType {
        @JsonProperty("id")
        private String id;

        public PriorityType(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }
    }
}