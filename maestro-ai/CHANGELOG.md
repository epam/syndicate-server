CHANGELOG
=========
# [1.5.0] – 2025-08-22

### Added
- **User command `close_issue`** — lets a user close their own ticket from a user channel; posts a support-side note and transitions the remote ticket to **Done**.
- **Support command `manage_course_channel`** (`link|unlink|get`) — configure a mapping between a *course alias* and a *support channel alias* via `AI_COURSE_TO_CHANNEL_MAPPING` setting. This allows routing “issues for course A go to channel B.”
- **`remove_schedule` can target specific users** — optionally mention agents (`@mention`, `@self`) to remove only those users instead of clearing all shifts.
- **Restore default templates** — new `restore_default_templates` command to repopulate default Teams/e-mail templates from resource folders.

### Changed
- **Support `done_issue` flow** — internal command renamed to `SUPPORT_DONE_ISSUE` (alias remains `done_issue`).
- **`get_issues` list** — e-mail-originated items are explicitly labeled **From Email** when there’s no original message link.
- **Templates** — Teams rendering moved to **TeamsV2** template set (adds a success template);
- **Touch issue** — touching an issue now leaves a ticket comment and (where applicable) assigns the ticket to the toucher’s e-mail.
- **Permissions text** — clearer “no permission” message in `update_context`.

### Removed
- **TemplateValidator** — startup template checker removed.

### Fixed
- **done_issue** command — now set assignee to ticket if there was no assignee before.
- **E-mail ↔ Teams chat bridging** — improved consistency of message/template handling in chat mode (aligned TeamsV2/Email defaults, additional request flags). *(behavioral outcome supported by template and request model changes)*
- **`get_issues` e-mail marker** — e-mail items are clearly marked (see **Changed**).


# [1.4.0] – 2025-07-24

### Added
- **Inbound e-mail channel**
  - New `SyndiEmailReceiverHandler`, MIME parsing improvements and attachment support (content-ID handling, metadata extraction) enable users to open and continue tickets directly from e-mail threads.
- **New bot commands**
  - `touch_issue` — refreshes an issue’s `modificationTime` to prevent auto-closure.
  - `manage_work_calendar` — add / remove / list work-day overrides for the support calendar.
- **Threading fields for outgoing mail** (`priority`, `replyTo`, `inReplyTo`) plus `contentId` on `MailAttachment`.;

### Changed
- **Command & response refactor**
  - Unified bot replies under `TeamsResponse`, replacing older `ChatResponse` paths across all commands (e.g., `CleanCommand`, `DisableChatModeCommand`, etc.).
- **Jira / ticketing**
  - Response DTO renamed `CreateIssueResponse` → `CreateTicketResponse`; transition API now accepts an optional resolution name, enabling “Closed → Done” flows.;
- **Support scheduling**
  - Time-zone–aware slot creation and new `WorkCalendarDay` overrides; schedule commands updated accordingly.
- **Observability & robustness**
  - TRACE-level logging added to request processors, richer error logs, and duplicate-message protection in the SQS listener.;
- **Module exports** extended (`core.processor`, `core.service.notifier`, etc.) and Java module requires for e-mail packages added.;

### Removed
- Deprecated `RagContextUpdateRequest` admin DTO.;
- Obsolete `MsTeamsUtils.calculateHmacValueFromMessage` helper.;

### Fixed
- Proper handling of duplicate SQS message IDs now prevents re-processing instead of throwing.;
- Support-schedule parsing now validates time ranges and day names more strictly.;
- Numerous NPE and logging-context fixes across command handlers.


# [1.3.0] - 2025-06-05

### Support Schedule Commands Update
- Updated `add_support_member` and `remove_schedule` commands to support specifying multiple days using `{monday, tuesday, friday}` or `all_week`.
- For a single day, curly braces are not required (e.g., `monday`).
- Updated command examples and help in the code and documentation.

### Jira Integration & Ticketing
* Added support for ensuring Jira components exist and assigning them to issues automatically.
* New methods for creating, retrieving, and assigning Jira components.
* Added new model classes for Jira component management.
* Refactored label update logic to support add, set, and remove actions for Jira issue labels.
* Added ability to set spent time on Jira issues with comments.
* Improved error handling and logging for Jira issue transitions.
* Added retry logic for fetching transitions.

### AI Support Flow & Issue Creation
- Improved logic for clarifying user courses and tasks when creating issues.
- Now assigns special labels and Jira components when course or task is undefined.
- Enhanced markdown formatting for user prompts.
- Improved issue creation flow, including more robust ID generation and status handling.
- Improved filtering and validation of user runs/courses based on start/end dates.
- Improved support channel message formatting and attachment handling.
- Added more detailed comments and labels to Jira tickets during support flow.

### SQS Listener & Messaging
- Simplified and improved SQS message processing logic.
- Added deduplication for message IDs to prevent double-processing.
- Removed unused template and settings dependencies.

### General Improvements
- Exported new utility packages and required additional dependencies in module-info.java files.
- Added and improved logging throughout the codebase for better traceability and debugging.
- Fixed issues with image handling and Jira integration.
- Improved error handling and robustness in several flows.
- Replaced old deprecated teams-bot-api service with new one based on manual api calls for better control and flexibility.

### Support Message Formatting Improvements
- Updated mention tag replacement logic to use Teams `<at>` mention format instead of Skype schema span.
- Added a new method to extract and use HTML content from activity attachments for improved message formatting.

# [1.2.0]
* Context improvements:
  * Added persistent user message storage
  * Added ability to pass task information to requests
  * Added image recognition for requests and kb data
  * Make RAG data hierarchical instead of flat
  * Added ability to load, store and use tasks data from git repo
* Added monitoring tool to docker files
  * Added config files for grafana and prometheus
  * Added dashboard for grafana
  * To enable integration with prometheus add property `management.endpoints.web.exposure.include=prometheus`
* Update request flow
  * Added ask for course and for task
  * Added hybrid mode for requests
    * Auto-response flow available for courses with configured tasks
    * If a course do not have related tasks - auto-response flow will be skipped
* Minor fixes in command response format
* Fixes in jira tickets
  * Fixed comment formatting with llm messages
  * Added extended description for issue if issue pass auto-response flow
* Command changes
  * Native language commands moved to static commands:
    * `Mark issue as done` -> `done_issue` - issue id will be resolved from thread
    * `Redirect issue <issueId> <channelName>` -> `redirect_issue <issueId> <channelName>`
    * `Get issues` -> `get_issues`
  * `clean` command temporary disabled, will be rethinked or removed
  * Added new commands
    * `manage_task_linking` - to link tasks and courses
    * `update_tasks_context` - to upload task information from git
    * `set_task_comment` - to set additional comment for specific task
    * `get_courses` - to get list of available courses
    * `request_secret` - ask in private chat for secret data from issue creator
    * `manage_task_linking` - manage links between courses and tasks
* Settings and configuration:
  * `AI_RAG_CONTEXT_CONFIGURATION` - configuration that specify rag context flow and vector store params
  * `AI_ALIAS_TO_TASKS_TYPE_MAPPING` - store course to task mapping 
  * `AI_TASKS_SOURCE_INFORMATION` - store information about git repositories for tasks
  * Added ability to configure different llm model for different tasks `spring.ai.azure.openai.chat.options.*` 

# [1.1.0] - 10.03.2025
## Fixes and improvements
* Removed 'proxy-lambda' module 
* Removed rabbit flow and related logic
* Added Sqs listener and related configuration/listeners
* Added optional parameters to configuration:
  * `aws.sqs.access` - can be empty, so instance profile will be used
  * `aws.sqs.secret` 
  * `aws.sqs.session` 
  * `aws.sqs.region` - eu-central-1 is default
  * `aws.sqs.bot.queue.name` - sqs queue name/link
  * `spring.cloud.aws.sqs.enabled` - default is true, to disable sqs set to false
* Added `module-info.java` files to all AI related modules
* Fixed links forwarding in direct chat mode
* Fixed reminder message
* Added validation to prevent creating new issues from support thread with existing issue
* Fixed support commands execution from user channels
* Fixed formatting in view support schedules command `get_schedule`
* Fixed jira ticket title generation

## New features
* Added function that allows users to send secret data via private chat 
* Removed issueId as necessary parameter from close issue command, currently resolved by thread.
* Added report command `get_report`

# [1.0.0] - 01.01.2025
* Added base support bot functionality