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

package team.syndicate.core.model;

public class ProcessorRequest {
    private ProcessorType type;
    private ChatRequest chatRequest;
    private Issue issue;
    private boolean isOutdateUpdateActivity;
    private SkipProcessingResult skipProcessingResult;

    public ProcessorRequest(ProcessorType type, ChatRequest chatRequest, Issue issue, boolean isOutdateUpdateActivity) {
        this.type = type;
        this.chatRequest = chatRequest;
        this.issue = issue;
        this.isOutdateUpdateActivity = isOutdateUpdateActivity;
    }
    public ProcessorRequest(ProcessorType type, ChatRequest chatRequest, Issue issue) {
        this.type = type;
        this.chatRequest = chatRequest;
        this.issue = issue;
    }

    public boolean isOutdateUpdateActivity() {
        return isOutdateUpdateActivity;
    }

    public void setOutdateUpdateActivity(boolean outdateUpdateActivity) {
        isOutdateUpdateActivity = outdateUpdateActivity;
    }

    public ProcessorType getType() {
        return type;
    }

    public void setType(ProcessorType type) {
        this.type = type;
    }

    public ChatRequest getChatRequest() {
        return chatRequest;
    }

    public void setChatRequest(ChatRequest chatRequest) {
        this.chatRequest = chatRequest;
    }

    public Issue getIssue() {
        return issue;
    }

    public void setIssue(Issue issue) {
        this.issue = issue;
    }

    public SkipProcessingResult getSkipProcessingResult() {
        return skipProcessingResult;
    }

    public void setSkipProcessingResult(SkipProcessingResult skipProcessingResult) {
        this.skipProcessingResult = skipProcessingResult;
    }
}
