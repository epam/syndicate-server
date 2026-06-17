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

package team.syndicate.core.command;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */
public enum CommandEnum {
    HELP("help",
            "This command can provide info about bot functional",
            "@Syndi help"),
    CLEAN("clean",
            "This command purge all user dialog history with bot",
            "@Syndi clean",
            AccessType.SUPPORT,
            true),
    INIT_CHANNEL("init_support_channel",
            "This command will init support channel",
            "@Syndi init_support_channel <name_in_lowercase> <description>",
            AccessType.SUPPORT),
    REQUEST_SECRET("request_secret",
            "This command will request secret from user in private chat with your description",
            "@Syndi request_secret <description>",
            AccessType.SUPPORT),
    DELETE_CHANNEL("delete_support_channel",
            "This command will delete support channel",
            "@Syndi delete_support_channel <name_in_lowercase>",
            AccessType.SUPPORT),
    MANAGE_TASK_LINKING("manage_task_linking",
            "This command will manage task linking",
            "@Syndi manage_task_linking link|unlink|get",
            AccessType.SUPPORT),
    OPEN_CHAT("open_chat",
            "This command enable chat mode for issue thread. All messages to syndi will be redirected to user thread",
            "@Syndi open_chat",
            AccessType.SUPPORT),
    CLOSE_CHAT("close_chat",
            "This command disable chat mode for issue thread.",
            "@Syndi close_chat",
            AccessType.SUPPORT),
    GET_COURSES("get_courses",
            "Return list of available courses",
            "@Syndi get_courses",
            AccessType.SUPPORT),
    REPORT("get_report",
            "This command return issues report for specified period",
            "@Syndi get_report <10.03.2025-14.03.2025>",
            AccessType.SUPPORT),
    UPDATE_CONTEXT("update_rag_context",
            "This command will update RAG context data based on preconfigured KB pages",
            "@Syndi update_rag_context",
            AccessType.SUPPORT),
    UPDATE_TASK_CONTEXT("update_tasks_context",
            "This command will update tasks context data based on preconfigured git parameters",
            "@Syndi update_tasks_context",
            AccessType.SUPPORT),
    SET_TASK_COMMENT("set_task_comment",
            "This command will set task comment",
            "@Syndi set_task_comment <task_type> <number> <comment>",
            AccessType.SUPPORT),
    GET_ISSUE("get_issues",
            "Return list of related issues",
            "@Syndi get_issues"),
    REDIRECT_ISSUE("redirect_issue",
            "This command will redirect an issue to another support channel",
            "@Syndi redirect_issue <issueId> <channelName>",
            AccessType.SUPPORT),
    SUPPORT_DONE_ISSUE("done_issue",
            "This command will finish and close the issue and mark it as DONE. Also log spend time to ticket (if available).",
            "@Syndi done_issue <spend_time_in_hours>",
            AccessType.SUPPORT),
    USER_CLOSE_ISSUE("close_issue",
            "This command can be used to close the ticket if you have solved the problem yourself, without support intervention.",
            "@Syndi close_issue",
            AccessType.USER),
    ADD_SUPPORT_MEMBER("add_support_member",
            "This command will add support members to schedule. Use @self to mention self. " +
                    "You can specify one day (e.g. monday), multiple days (e.g. {monday, tuesday, friday}), or all_week.",
            "@Syndi add_support_member {monday, tuesday, friday} <channel> <time_slot(12:00-18:00)> <@mention1> <@mention2> <@self>",
            AccessType.SUPPORT),
    MANAGE_COURSE_CHANNEL("manage_course_channel",
            "Manage mapping between course alias and support channel alias",
            "@Syndi manage_course_channel link|unlink|get",
            AccessType.SUPPORT),
    CLEAN_SCHEDULE("remove_schedule",
            "Clean schedules for specified day(s) and channel. " +
                    "Optionally mention users (@mention, @self) to remove only them; otherwise all shifts are removed. " +
                    "Days can be a single day (monday), list ({monday, tuesday}) or all_week.",
            "@Syndi remove_schedule {monday, tuesday} <channel> <@mention1> <@self>",
            AccessType.SUPPORT),
    GET_SCHEDULE("get_schedule",
            "This command will return current schedule for specified day",
            "@Syndi get_schedule <day>",
            AccessType.SUPPORT),
    TOUCH_ISSUE("touch_issue",
            "This command will update the modification time of an issue to prevent auto-close.",
            "@Syndi touch_issue [issueId]",
            AccessType.SUPPORT),
    MANAGE_WORK_CALENDAR("manage_work_calendar",
            "This command manages the work calendar for support channels. Allowed subcommands: add, remove, get.",
            "@Syndi manage_work_calendar add <yyyy-MM-dd> <work|off> [comment]",
            AccessType.SUPPORT),
    RESTORE_DEFAULT_TEMPLATES("restore_default_templates",
            "This command restores default mail/teams templates from relative resource folders",
            "@Syndi restore_default_templates",
            AccessType.SUPPORT);
    private final String alias;
    private final String help;
    private final String example;
    private final AccessType type;
    private final boolean disabled;

    CommandEnum(String alias, String help, String example) {
        this.alias = alias;
        this.example = example;
        this.help = help;
        this.type = AccessType.ALL;
        this.disabled = false;
    }

    CommandEnum(String alias, String help, String example, AccessType type, boolean disabled) {
        this.alias = alias;
        this.help = help;
        this.example = example;
        this.type = type;
        this.disabled = disabled;
    }

    CommandEnum(String alias, String help, String example, AccessType type) {
        this.alias = alias;
        this.example = example;
        this.type = type;
        this.help = help;
        this.disabled = false;
    }

    public String getExample() {
        return example;
    }

    public AccessType getType() {
        return type;
    }

    public String getAlias() {
        return alias;
    }

    public String getHelp() {
        return help;
    }

    public boolean isDisabled() {
        return disabled;
    }

    public static CommandEnum getRelatedCommand(String message) {
        for (CommandEnum value : CommandEnum.values()) {
            if (message.startsWith(value.getAlias())) {
                return value;
            }
        }
        return HELP;
    }

    public static CommandEnum getRelatedCommandNullable(String message) {
        for (CommandEnum value : CommandEnum.values()) {
            if (message.startsWith(value.getAlias())) {
                return value;
            }
        }
        return null;
    }
}
