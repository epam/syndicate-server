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

package team.syndicate.core.command.model;

/**
 * @author Serhii Akhmetshin
 * Created: 08/11/2024
 */
public class CreateIssueResponse {
    private String issueId;
    private String createIssueResponse;

    public CreateIssueResponse() {
    }

    public CreateIssueResponse(String issueId, String createIssueResponse) {
        this.issueId = issueId;
        this.createIssueResponse = createIssueResponse;
    }

    public String getIssueId() {
        return issueId;
    }

    public void setIssueId(String issueId) {
        this.issueId = issueId;
    }

    public String getCreateIssueResponse() {
        return createIssueResponse;
    }

    public void setCreateIssueResponse(String createIssueResponse) {
        this.createIssueResponse = createIssueResponse;
    }
}
