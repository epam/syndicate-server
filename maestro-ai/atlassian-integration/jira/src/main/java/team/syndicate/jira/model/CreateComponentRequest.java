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

/**
 * @author Serhii Akhmetshin
 * Created: 12/05/2025
 */

public class CreateComponentRequest {

    @JsonProperty("name")
    private String name;

    @JsonProperty("project")
    private String projectKey;

    public CreateComponentRequest(String name, String projectKey) {
        this.name = name;
        this.projectKey = projectKey;
    }

    public String getName() {
        return name;
    }

    public String getProjectKey() {
        return projectKey;
    }
}
