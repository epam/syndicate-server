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

package team.syndicate.management.constant;

public final class SettingConstants {

    public static final String API_HOST_SETTING = "CORE_API_HOST";

    public static final String BASE_EXECUTION_DIRECTORY = "BASE_EXECUTION_DIRECTORY";

    // paas
    public static final String PAAS_PRE_ACTIVATION_HANDLERS = "PAAS_PRE_ACTIVATION_HANDLERS";
    public static final String PAAS_AFTER_ACTIVATION_OBSERVERS = "PAAS_AFTER_ACTIVATION_OBSERVERS";

    // ai&teams
    public static final String VECTOR_STORE_CONFIGURED = "VECTOR_STORE_CONFIGURED";
    public static final String SUPPORT_MODE = "AI_SUPPORT_MODE_ENABLE";
    public static final String AI_CHOOSE_CHANNEL_ENABLE = "AI_CHOOSE_CHANNEL_ENABLE";
    public static final String AI_AUTO_SUPPORT_ENABLED = "AI_AUTO_SUPPORT_ENABLED";
    public static final String AI_GENERATE_TITLE_ENABLED = "AI_GENERATE_TITLE_ENABLED";
    public static final String AI_OUTDATED_TICKET_SETTING = "AI_OUTDATED_TICKET_SETTING";
    public static final String TEAMS_SUPPORT_USERS = "TEAMS_SUPPORT_USERS";
    public static final String RAG_CONTEXT_LINKS = "RAG_CONTEXT_LINKS";
    public static final String SUPPORT_EMAIL_DOMAIN = "AI_SUPPORT_EMAIL_DOMAIN";
    public static final String JIRA_ENABLED = "JIRA_ENABLED";
    public static final String MAINTENANCE_ENABLED = "MAINTENANCE_ENABLED";
    public static final String RAG_CONTEXT_CONFIGURATION = "AI_RAG_CONTEXT_CONFIGURATION";
    public static final String ALIAS_TO_TASKS_TYPE_MAPPING = "AI_ALIAS_TO_TASKS_TYPE_MAPPING";
    public static final String AI_COURSE_TO_CHANNEL_MAPPING = "AI_COURSE_TO_CHANNEL_MAPPING";
    public static final String TASKS_SOURCE_INFORMATION = "AI_TASKS_SOURCE_INFORMATION";
    public static final String SYNDI_EMAIL_PROCESSING_ENABLED = "AI_SYNDI_EMAIL_PROCESSING_ENABLED";

    //integration
    public static final String INTEGRATION_RABBIT_SDK_INCOMING_POINTS = "INTEGRATION_RABBIT_SDK_INCOMING_POINTS";


    // reporting
    public static final String SAVING_OUTGOING_EMAILS_TO_S3_FOR_EMAILS = "SAVING_OUTGOING_EMAILS_TO_S3_FOR_EMAILS";

    private SettingConstants() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }
}
