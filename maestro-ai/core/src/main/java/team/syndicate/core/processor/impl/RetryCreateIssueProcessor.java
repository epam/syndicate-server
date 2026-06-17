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

package team.syndicate.core.processor.impl;

import com.microsoft.bot.schema.Activity;
import io.maestro3.sdk.internal.util.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.azure.openai.AzureOpenAiChatModel;
import org.springframework.ai.azure.openai.AzureOpenAiChatOptions;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.dao.IssueDao;
import team.syndicate.core.dao.SupportScheduleDao;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.ChatType;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.core.model.ProcessorType;
import team.syndicate.core.model.Selection;
import team.syndicate.core.model.TaskInformation;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.processor.IRetryCreateIssueProcessor;
import team.syndicate.core.service.IExternalUserInformationAggregator;
import team.syndicate.core.service.ILocalTeamsTemplateRenderingEngine;
import team.syndicate.core.service.IMessageHistoryService;
import team.syndicate.core.service.ISimilaritySearcher;
import team.syndicate.core.service.ITaskHelper;
import team.syndicate.core.service.ITaskInformationService;
import team.syndicate.core.service.ITicketServiceFactory;
import team.syndicate.core.service.notifier.IResponseNotifier;
import team.syndicate.core.service.notifier.ITeamsBotAdapter;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.dao.repository.ICourseDao;
import team.syndicate.dao.repository.ITenantSettingsDao;
import team.syndicate.entity.db.course.Course;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.utils.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


@Service
public class RetryCreateIssueProcessor extends AbstractIssueProcessor implements IRetryCreateIssueProcessor {
    private static final Logger LOG = LoggerFactory.getLogger(RetryCreateIssueProcessor.class);
    private static final Set<String> POSITIVE_ANSWERS = Set.of(
            "yes", "так", "да", "yep", "sure", "of course", "definitely", "certainly", "affirmative", "ok", "okay"
    );
    private static final Set<String> NEGATIVE_ANSWERS = Set.of(
            "no", "ні", "нет", "nope", "not really", "never", "nah", "negative"
    );
    private final AzureOpenAiChatOptions azureOpenAiChatOptions;
    private final ITaskHelper taskHelper;

    @Autowired
    public RetryCreateIssueProcessor(IssueDao issueDao, ChannelDao channelDao, ITeamsBotAdapter<TeamsResponse> botAdapter,
                                     @Value("${spring.ai.azure.openai.chat.options.deployment-name}") String defaultDeployment,
                                     @Value("${spring.ai.azure.openai.chat.options.generation-deployment}") String generationDeployment,
                                     @Value("${ticket.service.project}") String projectForTickets,
                                     @Value("${environment.component:}") String env,
                                     @Value("${ms.teams.bot.name}") String botName, ISettingService service,
                                     @Value("${reporting.inbound.support.syndi.email}") String botEmail,
                                     AzureOpenAiChatModel chatClient, ILocalTeamsTemplateRenderingEngine templateEngine,
                                     ITicketServiceFactory ticketService, IResponseNotifier responseNotifier,
                                     IExternalUserInformationAggregator informationAggregator,
                                     SupportScheduleDao supportScheduleDao, ISimilaritySearcher similaritySearcher,
                                     IMessageHistoryService messageHistoryService, ITaskInformationService taskInformationService,
                                     ITenantSettingsDao tenantSettingsDao, ICourseDao courseDao,
                                     @Value("${ms.teams.bot.tenant}") String botTenantId,
                                     @Value("${support.base.channel}") String baseChannel,
                                     ITaskHelper taskHelper) {
        super(ticketService, projectForTickets, messageHistoryService, chatClient, defaultDeployment,
                issueDao, supportScheduleDao, channelDao, templateEngine, responseNotifier, service, informationAggregator, botTenantId,
                botAdapter, taskInformationService, botName, similaritySearcher, generationDeployment, tenantSettingsDao,
                courseDao, botEmail, baseChannel, env);
        this.azureOpenAiChatOptions = AzureOpenAiChatOptions.builder().deploymentName(defaultDeployment).build();
        this.taskHelper = taskHelper;
    }

    @Override
    public ChatResponse process(ChatRequest request) {
        LOG.info("Processing retry issue creation processor");
        if (!isAvailableToProcess(request)) {
            return null;
        }
        Issue issue = request.getIssue();
        if (issue == null || !issue.isSmartReplyProcess()) {
            LOG.trace("Failed to find related issue or smart reply flow is not available for this issue");
            return null;
        }
        String message = request.getMessage().replace(botName, "").trim();
        Optional<Boolean> ai_support = service.getValue(SettingConstants.AI_AUTO_SUPPORT_ENABLED);
        if (!ai_support.orElse(Boolean.FALSE)) {
            LOG.trace("Auto-support flow disabled request will be redirected to support as is");
            return sendRequestToSupportChannel(request, issue, message, true, false);
        }
        if (issue.getStatus() == IssueStatus.COURSE_INFO_REQUESTED) {
            ChatResponse chatResponse = processCourseFlow(issue, request);
            if (chatResponse != null) {
                LOG.trace("Course clarification request processing");
                return chatResponse;
            }
        }
        if (issue.getStatus() == IssueStatus.TASK_INFO_PENDING) {
            ChatResponse chatResponse = processRequestTaskFlow(issue);
            if (chatResponse != null) {
                LOG.trace("Task information request processing");
                return chatResponse;
            }
        }
        if (issue.getStatus() == IssueStatus.TASK_INFO_REQUESTED) {
            ChatResponse chatResponse = processResponseTaskFlow(issue, request);
            if (chatResponse != null) {
                LOG.trace("Task information response processed");
                return chatResponse;
            }
        }
        if (issue.getStatus() == IssueStatus.FIRST_SUGGESTION_WAITING) {
            ChatResponse chatResponse = retryLlmSupport(request, issue, message, IssueStatus.FIRST_SUGGESTION_FEEDBACK_WAITING);
            if (chatResponse != null) {
                LOG.trace("Providing first suggestion for user");
                return chatResponse;
            }
        }

        if (issue.getStatus() == IssueStatus.FIRST_SUGGESTION_FEEDBACK_WAITING) {
            ChatResponse yesNoChatResponse = getYesNoChatResponse(issue, message);
            if (yesNoChatResponse != null) {
                return yesNoChatResponse;
            }
            if (POSITIVE_ANSWERS.contains(message.toLowerCase())) {
                return resolveIssueBySyndi(issue, message);
            } else {
                return getAskClarificationResponse(issue);
            }
        }
        if (issue.getStatus() == IssueStatus.ADDITIONAL_INFO_REQUESTED) {
            LOG.trace("Providing second suggestion for user");
            return retryLlmSupport(request, issue, message, IssueStatus.SECOND_SUGGESTION_PROVIDED);
        }
        if (issue.getStatus() == IssueStatus.WAITING_SUPPORT_REQUEST_CREATION) {
            return sendRequestToSupportChannel(request, issue, message, true, false);
        }
        ChatResponse response = getYesNoChatResponse(issue, message);
        if (response != null) {
            return response;
        }
        if (POSITIVE_ANSWERS.contains(message.toLowerCase())) {
            return resolveIssueBySyndi(issue, message);
        } else {
            return sendRequestToSupportChannel(request, issue, message, true, false);
        }
    }

    private boolean isAvailableToProcess(ChatRequest request) {
        if (request.getChatType() == ChatType.BOT_MESSAGE) {
            Activity activity = request.getActivity();
            String sourceChannelId = ChatUtils.extractChannelId(activity);
            LOG.trace("Source activity channel {}", sourceChannelId);
            Optional<Channel> supportChannelOptional = channelDao.findById(sourceChannelId);
            boolean isSupportChannel = supportChannelOptional.isPresent();
            if (isSupportChannel) {
                LOG.trace("Request created from support channel. RetryCreateIssueProcessor processor cant process request");
                return false;
            }
            return true;
        } else return request.getChatType() == ChatType.EMAIL && request.getIssue() != null;
    }

    @Override
    public ProcessorType getType() {
        return ProcessorType.RETRY_CREATE_ISSUE;
    }

    private ChatResponse processResponseTaskFlow(Issue issue, ChatRequest request) {
        String message = request.getMessage();
        Message userMsg = new UserMessage(message);
        messageHistoryService.addMessages(issue.getId(), userMsg);
        List<TaskInformation> availableTasks = taskInformationService.getCourseInformationMeta(issue.getCourseAlias());
        Map<String, List<TaskInformation>> tasksGroupedByType = getRelatedTasks(issue);

        Selection selection = taskHelper.identifyTask(message, availableTasks);
        if (selection.task() == null || selection.needsClarification()) {
            LOG.trace("Failed to extract task from user response");
            String defaultTaskMsg = buildTasksMarkdown(tasksGroupedByType);
            String taskClarificationRequest = "Can't find related task cause " + selection.reason() + " . Please indicate which " +
                    "task is relevant to your question **(use task name)**.\n" + defaultTaskMsg;
            messageHistoryService.addMessages(issue.getId(), new AssistantMessage(taskClarificationRequest));
            Map<String, Object> dataForTemplate = Map.of("error", "Can't find related task cause " + selection.reason(),
                    "tasksGroupedByType", tasksGroupedByType);
            return buildBotMessageResponse(issue, taskClarificationRequest, issue.getIssueSource(),
                    issue.getIssueSource().getHolder().taskClarificationTemplate(), dataForTemplate);
        } else {
            LOG.trace("Task extracted from user response. Number {}, type {}", selection.task().getNumber(), selection.task().getType());
            issue.setTaskId(selection.task().getNumber());
            issue.setTaskType(selection.task().getType());
            issue.setStatus(IssueStatus.FIRST_SUGGESTION_WAITING);
            if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(issue.getRemoteTicketId())) {
                ticketService.async().setLabels(issue.getRemoteTicketId(),
                        List.of(selection.task().getName()
                                .replaceAll("[^a-zA-Z0-9\\s]", "")
                                .trim()
                                .replaceAll("\\s+", "-")
                                .toLowerCase()));
            }
            issueDao.save(issue);
            return null;
        }
    }

    private ChatResponse processRequestTaskFlow(Issue issue) {
        if (issue.getCourseAlias() == null || AiConstants.GENERAL_COURSE.equalsIgnoreCase(issue.getRunAlias())) {
            LOG.trace("Course alias is not specified or specified as general");
            issue.setStatus(IssueStatus.WAITING_SUPPORT_REQUEST_CREATION);
            return null;
        }
        List<TaskInformation> availableTasks = taskInformationService.getCourseInformationMeta(issue.getCourseAlias());
        if (CollectionUtils.isEmpty(availableTasks)) {
            LOG.trace("Task information is not available. Auto-response flow not available");
            issue.setStatus(IssueStatus.WAITING_SUPPORT_REQUEST_CREATION);
            return null;
        }

        Map<String, List<TaskInformation>> tasksGroupedByType = getRelatedTasks(issue);

        TaskInformationDto taskInformationDto = null; //todo extract task from adapter
        LOG.trace("Requesting task interaction with user");
        String taskClarificationRequest = buildTasksMarkdown(tasksGroupedByType);
        issue.setStatus(IssueStatus.TASK_INFO_REQUESTED);
        issueDao.updateStatus(issue.getId(), IssueStatus.TASK_INFO_REQUESTED);
        messageHistoryService.addMessages(issue.getId(), new AssistantMessage(taskClarificationRequest));
        Map<String, Object> dataForTemplate = Map.of("tasksGroupedByType", tasksGroupedByType);
        return buildBotMessageResponse(issue, taskClarificationRequest, issue.getIssueSource(),
                issue.getIssueSource().getHolder().taskClarificationTemplate(), dataForTemplate);
    }

    private ChatResponse processCourseFlow(Issue issue, ChatRequest request) {
        LOG.trace("Processing course information");
        List<Message> messages = messageHistoryService.getMessages(issue.getId());
        UserMessage userMessage = new UserMessage(request.getMessage());
        messages.add(userMessage);
        messages.add(new SystemMessage("Extract course alias from this message history. "
                + "Return only alias or 'general' without any other text."));
        org.springframework.ai.chat.model.ChatResponse call = chatClient.call(new Prompt(messages, azureOpenAiChatOptions));
        String courseAlias = call.getResult().getOutput().getText();
        LOG.trace("Extracted course `{}`", courseAlias);
        Optional<Course> courseOptional = courseDao.findByCourseId(courseAlias);
        messageHistoryService.addMessages(issue.getId(), userMessage);
        if (courseOptional.isPresent() || AiConstants.GENERAL_COURSE.equalsIgnoreCase(courseAlias)) {
            LOG.trace("Course found or specified as general");
            issue.setCourseAlias(courseAlias);
            Map<String, Object> meta = issue.getMeta();
            String runIds = (String) meta.get(AiConstants.RUN_IDS);
            String[] ids = runIds.split(",");
            List<CourseInformationDto> courseRelatedToRun = getCourseRelatedToRun(ids);
            Optional<CourseInformationDto> courseInformationDto = courseRelatedToRun.stream().filter(c -> c.courseId().equalsIgnoreCase(courseAlias)).findFirst();
            if (courseInformationDto.isPresent()) {
                issue.setRunAlias(courseInformationDto.get().runSetting().getTenant());
            } else {
                LOG.warn("Failed to get course info for alias {}", courseAlias);
            }
            issue.setStatus(IssueStatus.TASK_INFO_PENDING);
            issueDao.save(issue);
            LOG.trace("Course data updated. Waiting for task information");
            if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(issue.getRemoteTicketId())) {
                ticketService.async().ensureComponentExistsAndAssignToIssue(projectForTickets, issue.getRunAlias(),
                        issue.getRemoteTicketId());
            }
            return null;
        } else {
            LOG.trace("Failed to extract course. Reasking user");
            Map<String, Object> meta = issue.getMeta();
            String courseIds = (String) meta.get(AiConstants.RUN_IDS);
            String[] ids = courseIds.split(",");
            List<CourseInformationDto> courseRelatedToRun = getCourseRelatedToRun(ids);
            String availableRuns = courseRelatedToRun.stream()
                    .map(c -> "- **" + c.courseId() + "**: " + c.courseName())
                    .collect(Collectors.joining("\n"));

            String courseClarificationRequest = "Sorry, I can't find the specified course `" + courseAlias + "`. " +
                    "Please choose one of the available courses below or use `general` if your question isn't course-specific.\n\n" +
                    "### Available Courses:\n" + availableRuns;
            messageHistoryService.addMessages(issue.getId(), new AssistantMessage(courseClarificationRequest));
            Map<String, Object> dataForTemplate = Map.of("error", "Sorry, I can't find the specified course - " + courseAlias,
                    "courseRelatedToRun", courseRelatedToRun);
            LOG.trace("Course clarification request prepared. Available user runs {}", courseIds);
            return buildBotMessageResponse(issue, courseClarificationRequest, issue.getIssueSource(),
                    issue.getIssueSource().getHolder().courseClarificationTemplate(), dataForTemplate);
        }
    }

    private ChatResponse getAskClarificationResponse(Issue issue) {
        LOG.trace("Preparing clarification request");
        String response = "Could you please share a bit more detail about the issue you're facing? " +
                "Also, let me know why the previous suggestion didn’t help—this will help me find " +
                "a better solution for you.";
        messageHistoryService.addMessages(issue.getId(),
                new UserMessage("Not helped"),
                new AssistantMessage(response));
        issue.setStatus(IssueStatus.ADDITIONAL_INFO_REQUESTED);
        issueDao.updateStatus(issue.getId(), IssueStatus.ADDITIONAL_INFO_REQUESTED);
        return buildBotMessageResponse(issue, response, issue.getIssueSource(), issue.getIssueSource().getHolder().clarificationTemplate());
    }

    private ChatResponse getYesNoChatResponse(Issue issue, String message) {
        boolean isYesOrNo = isIsYesOrNo(message);
        if (!isYesOrNo) {
            LOG.trace("User request is not yes/no");
            ChatType issueSource = issue.getIssueSource();
            return buildBotMessageResponse(issue, "", issueSource, issueSource.getHolder().yesNoClarificationTemplate(), Map.of(
                    "issueId", issue.getId()));
        }
        return null;
    }

    private static boolean isIsYesOrNo(String message) {
        String normalized = message.trim().toLowerCase();
        return POSITIVE_ANSWERS.contains(normalized) || NEGATIVE_ANSWERS.contains(normalized);
    }

    private ChatResponse resolveIssueBySyndi(Issue issue, String message) {
        LOG.info("Resolving issue y Syndi");
        String response = "We are glad we were able to help you. If you still need help, you can contact us again";
        if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(issue.getRemoteTicketId())) {
            ticketService.async().addCommentToIssue(issue.getRemoteTicketId(), issue.getCreator().getName() + ": " + message);
            ticketService.async().addCommentToIssue(issue.getRemoteTicketId(), "LLM: " + response);
            ticketService.async().addLabels(issue.getRemoteTicketId(), List.of(AiConstants.TicketMarkers.SOLVED_SYNDI));
            ticketService.async().transitionIssue(issue.getRemoteTicketId(), "Close", "Done");
        }
        issue.setStatus(IssueStatus.DONE);
        issueDao.save(issue);
        messageHistoryService.dropHistory(issue.getId());

        return buildBotMessageResponse(issue, response, issue.getIssueSource(),
                issue.getIssueSource().getHolder().successMessageTemplate());
    }

    private ChatResponse retryLlmSupport(ChatRequest request, Issue issue, String message, IssueStatus status) {
        LOG.info("Generating new llm suggestion");
        String newSuggestion = getLlmSupport(issue, request, "", request.getMessage());
        if (StringUtils.isBlank(newSuggestion)) {
            LOG.info("Failed to process llm suggestion");
        }
        if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(issue.getRemoteTicketId())) {
            ticketService.async().addCommentToIssue(issue.getRemoteTicketId(), issue.getCreator().getName() + ": " + message);
            ticketService.async().addCommentToIssue(issue.getRemoteTicketId(), "LLM: " + newSuggestion);
        }
        issue.setStatus(status);
        issueDao.updateStatus(issue.getId(), status);
        return buildBotMessageResponse(issue, newSuggestion,
                issue.getIssueSource(),
                issue.getIssueSource().getHolder().llmResponse());
    }
}
