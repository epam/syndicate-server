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

import team.syndicate.core.utils.AiConstants;

/**
 * @author Serhii Akhmetshin
 * Created: 04/07/2024
 */
public enum ChatType {
    BOT_MESSAGE(new TemplateHolder(
            AiConstants.Templates.TeamsV2.DEFAULT_TEMPLATE,
            AiConstants.Templates.TeamsV2.LLM_RESPONSE,
            AiConstants.Templates.TeamsV2.CLARIFICATION_TEMPLATE,
            AiConstants.Templates.TeamsV2.TASK_CLARIFICATION_TEMPLATE,
            AiConstants.Templates.TeamsV2.COURSE_CLARIFICATION_TEMPLATE,
            AiConstants.Templates.TeamsV2.DIRECT_TO_SUPPORT,
            AiConstants.Templates.TeamsV2.YES_NO_CLARIFICATION_TEMPLATE,
            AiConstants.Templates.TeamsV2.SUCCESS_TEMPLATE
            ),
            AiConstants.TEAMS_REMINDER_TEMPLATE),
    EMAIL(new TemplateHolder(
            AiConstants.Templates.Email.DEFAULT_TEMPLATE,
            AiConstants.Templates.Email.LLM_RESPONSE,
            AiConstants.Templates.Email.CLARIFICATION_TEMPLATE,
            AiConstants.Templates.Email.TASK_CLARIFICATION_TEMPLATE,
            AiConstants.Templates.Email.COURSE_CLARIFICATION_TEMPLATE,
            AiConstants.Templates.Email.DIRECT_TO_SUPPORT,
            AiConstants.Templates.Email.YES_NO_CLARIFICATION_TEMPLATE,
            AiConstants.Templates.Email.SUCCESS_TEMPLATE
            ),
            AiConstants.EMAIL_REMINDER_TEMPLATE);

    private final TemplateHolder holder;
    private final String reminder;

    ChatType(TemplateHolder holder, String reminder) {
        this.holder = holder;
        this.reminder = reminder;
    }

    public TemplateHolder getHolder() {
        return holder;
    }

    public String getRemainder(String botName) {
        return reminder.replace("%s", botName);
    }

    public record TemplateHolder(String defaultTemplate, String llmResponse, String clarificationTemplate,
                                 String taskClarificationTemplate, String courseClarificationTemplate,
                                 String directToSupportTemplate, String yesNoClarificationTemplate,
                                 String successMessageTemplate) {
    }
}

