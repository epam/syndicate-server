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

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */
public enum IssueStatus {
    WAITING("Issue in WAITING state"),
    AUTO_REPLY("Issue in AUTO_REPLY state"),
    COURSE_INFO_PENDING("Issue in COURSE_INFO_PENDING state"),
    COURSE_INFO_REQUESTED("Issue in COURSE_INFO_REQUESTED state"),
    TASK_INFO_PENDING("Issue in TASK_INFO_PENDING state"),
    TASK_INFO_REQUESTED("Issue in TASK_INFO_REQUESTED state"),
    FIRST_SUGGESTION_WAITING("Issue in FIRST_SUGGESTION_WAITING state"),
    FIRST_SUGGESTION_FEEDBACK_WAITING("Issue in FIRST_SUGGESTION_FEEDBACK_WAITING state"),
    ADDITIONAL_INFO_REQUESTED("Issue in ADDITIONAL_INFO_REQUESTED state"),
    SECOND_SUGGESTION_PROVIDED("Issue in SECOND_SUGGESTION_PROVIDED state"),
    WAITING_SUPPORT_REQUEST_CREATION("Issue in WAITING_SUPPORT_REQUEST_CREATION state"),
    CHAT_OPEN("Issue is processing"),
    IN_PROGRESS("Issue is processing"),
    DONE("Issue closed");
    public static final String TRANSACTIONAL_DESCRIPTION = "Issue is processing";
    private final String description;

    IssueStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
