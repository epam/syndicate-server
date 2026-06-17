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

package team.syndicate.core.utils;

import org.apache.commons.text.StringEscapeUtils;

/**
 * @author Serhii Akhmetshin
 * Created: 05/02/2025
 */
public class AiConstants {
    public static final String RUN_IDS = "courses_ids";
    public static final String GENERAL_COURSE = "GENERAL";
    public static final String TEAMS_REMINDER_TEMPLATE = "Reminder: To continue the conversation with %s, " +
            "please mention %s(@%s) at the beginning of each message.";
    public static final String EMAIL_REMINDER_TEMPLATE = "Reminder: To continue your conversation with %s, " +
            "please reply to this email via Reply-To button. " +
            "If you send a new email instead of replying, a new issue will be created.";
    public static final String DEFAULT_TEAMS_SERVICE_URL_PATTERN = "https://smba.trafficmanager.net/emea/%s/";
    public static final String HELP_PRIVATE = StringEscapeUtils.escapeJava("To attach secret link to an issue you should:" +
            "\n1. Have opened issue" +
            "\n2. Specify in the message a link to the secret using the secret service (https://secret.epam.com)." +
            "\n3. Specify the issue id. If it is a single issue, you don't have to specify it.");

    public static class TicketMarkers {
        public static final String NOT_SOLVED_SYNDI = "not-solved-by-syndi";
        public static final String SOLVED_SYSTEM = "solved-by-system";
        public static final String SOLVED_SYNDI = "solved-by-syndi";
        public static final String TASK_UNDEFINED = "task-undefined";
        public static final String RUN_UNDEFINED = "UNDEFINED_RUN";
    }

    public static class Email {
        public static final String CUSTOM_HEADER = "X-Syndi-Issue-Id";
    }

    public static class Templates {
        public static class Teams {
            public static final String AI_BOT_RESPONSE = "/msteams/ai_bot_response.json";
            public static final String MS_TEAMS_CREATE_ISSUE = "/msteams/create_issue.json";
            public static final String RAG_USER_TEMPLATE = "/rag_user_template.st";
            public static final String USER_TEMPLATE = "/user_template.st";
            public static final String VALIDATE_TEMPLATE = "/validate_template.st";
            public static final String RAG_SYSTEM_TEMPLATE = "/rag_system_template.st";
            public static final String SELECT_CHANNEL_TEMPLATE = "/select_channel_template.st";
            public static final String SYSTEM_TASK_INFORMATION = "/system_task_information.st";
            public static final String SYSTEM_EMAIL_FORMATTING = "/email_formatting_msg.st";
            public static final String SYSTEM_TEMPLATE_SUPPORT = "/system_template_support.st";
            public static final String SYSTEM_TEMPLATE = "/system_template.st";
            public static final String SYSTEM_TEMPLATE_RERANK = "/system_template_rerank.st";
        }
        public static class TeamsV2 {
            public static final String CLARIFICATION_TEMPLATE = "card_ai_clarification";
            public static final String DEFAULT_TEMPLATE = "card_ai_default";
            public static final String SUCCESS_TEMPLATE = "card_ai_success";
            public static final String TASK_CLARIFICATION_TEMPLATE = "card_task_clarification";
            public static final String COURSE_CLARIFICATION_TEMPLATE = "card_course_clarification";
            public static final String LLM_RESPONSE = "card_bot_response";
            public static final String DIRECT_TO_SUPPORT = "card_to_support";
            public static final String YES_NO_CLARIFICATION_TEMPLATE = "card_yes_no";
            public static final String INVALID_ACTIVITY_TEMPLATE = "card_invalid_activity";
            public static final String ISSUE_CLOSED = "card_issue_closed";
        }

        public static class Email {
            public static final String CLARIFICATION_TEMPLATE = "ai_clarification_template";
            public static final String DEFAULT_TEMPLATE = "ai_default_template";
            public static final String SUCCESS_TEMPLATE = "ai_success_template";
            public static final String TASK_CLARIFICATION_TEMPLATE = "ai_task_clarification_template";
            public static final String COURSE_CLARIFICATION_TEMPLATE = "ai_course_clarification_template";
            public static final String LLM_RESPONSE = "ai_response_template";
            public static final String DIRECT_TO_SUPPORT = "ai_to_support_template";
            public static final String YES_NO_CLARIFICATION_TEMPLATE = "ai_yes_no_template";
        }
    }
}

