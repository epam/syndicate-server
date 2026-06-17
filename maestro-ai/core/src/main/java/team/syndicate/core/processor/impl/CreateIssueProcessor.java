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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.microsoft.bot.schema.Activity;
import com.microsoft.bot.schema.ChannelAccount;
import io.maestro3.sdk.internal.util.CollectionUtils;
import io.maestro3.sdk.internal.util.JsonUtils;
import io.maestro3.sdk.internal.util.StringUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.text.StringEscapeUtils;
import org.jetbrains.annotations.Nullable;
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
import team.syndicate.core.command.exception.DataException;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.dao.IssueDao;
import team.syndicate.core.dao.SupportScheduleDao;
import team.syndicate.core.model.AadEntry;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.ChatType;
import team.syndicate.core.model.CreateTicketResponse;
import team.syndicate.core.model.HistoryMark;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.core.model.ProcessorType;
import team.syndicate.core.model.TaskInformation;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.model.UserDataDto;
import team.syndicate.core.processor.ICreateIssueProcessor;
import team.syndicate.core.service.IExternalUserInformationAggregator;
import team.syndicate.core.service.ILocalTeamsTemplateRenderingEngine;
import team.syndicate.core.service.IMessageHistoryService;
import team.syndicate.core.service.ISimilaritySearcher;
import team.syndicate.core.service.ITaskInformationService;
import team.syndicate.core.service.ITicketServiceFactory;
import team.syndicate.core.service.notifier.IResponseNotifier;
import team.syndicate.core.service.notifier.ITeamsBotAdapter;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.dao.repository.ICourseDao;
import team.syndicate.dao.repository.ITenantSettingsDao;
import team.syndicate.entity.db.course.Course;
import team.syndicate.entity.db.setting.TenantSettings;
import team.syndicate.entity.db.user.User;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 10/06/2025
 */
@Service
public class CreateIssueProcessor extends AbstractIssueProcessor implements ICreateIssueProcessor {
    private static final Logger LOG = LoggerFactory.getLogger(CreateIssueProcessor.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX");

    private static final Message TITLE_SYSTEM_MSG = new SystemMessage("Based on a request from a user, " +
            "formulate a short (up to 100 characters) description for a support ticket. Return only text response," +
            " do not use special characters. Use English language.");

    private final String systemMessage;
    private final String ticketBaseUrl;
    private final AzureOpenAiChatOptions azureOpenAiChatOptions;

    @Autowired
    public CreateIssueProcessor(IssueDao issueDao, ChannelDao channelDao,
                                @Value("${ms.teams.bot.name}") String botName,
                                @Value("${environment.component:}") String env,
                                @Value("${reporting.inbound.support.syndi.email}") String botEmail,
                                @Value("${spring.ai.azure.openai.chat.options.deployment-name}") String defaultDeployment,
                                @Value("${spring.ai.azure.openai.chat.options.generation-deployment}") String generationDeployment,
                                ILocalTeamsTemplateRenderingEngine templateEngine,
                                ISettingService service,
                                AzureOpenAiChatModel chatClient,
                                ITicketServiceFactory ticketService,
                                @Value("${support.base.channel}") String baseChannel,
                                @Value("${ticket.service.project}") String projectForTickets,
                                @Value("${ms.teams.bot.tenant}") String botTenantId,
                                @Value("${jira.url}") String ticketBaseUrl, ITeamsBotAdapter<TeamsResponse> botAdapter,
                                SupportScheduleDao supportScheduleDao,
                                IResponseNotifier responseNotifier, IExternalUserInformationAggregator informationAggregator,
                                ISimilaritySearcher similaritySearcher, IMessageHistoryService messageHistoryService,
                                ITaskInformationService taskInformationService, ITenantSettingsDao tenantSettingsDao,
                                ICourseDao courseDao) {
        super(ticketService, projectForTickets, messageHistoryService, chatClient, defaultDeployment,
                issueDao, supportScheduleDao, channelDao, templateEngine, responseNotifier, service, informationAggregator, botTenantId,
                botAdapter, taskInformationService, botName, similaritySearcher, generationDeployment, tenantSettingsDao,
                courseDao, botEmail, baseChannel, env);
        this.systemMessage = templateEngine.loadTemplate(AiConstants.Templates.Teams.RAG_SYSTEM_TEMPLATE);
        this.ticketBaseUrl = ticketBaseUrl;
        this.azureOpenAiChatOptions = AzureOpenAiChatOptions.builder()
                .deploymentName(defaultDeployment)
                .build();
    }

    @Override
    public ProcessorType getType() {
        return ProcessorType.CREATE_ISSUE;
    }

    @Override
    public ChatResponse process(ChatRequest request) {
        String identifier = request.getRequester().getEmail();
        LOG.info("Received create issue request from {}", identifier);
        Activity activity = request.getActivity();
        if (request.getIssue() != null) {
            return buildBotMessageResponse("Issue can't be created in this thread because it " +
                            "is already assigned to issue " + request.getIssue().getId(), request.getChatType(),
                    request.getChatType()
                            .getHolder()
                            .defaultTemplate());
        }
        if (request.getChatType() == ChatType.BOT_MESSAGE) {
            ChatResponse validationFailedResponse = validateChatRequest(activity);
            if (validationFailedResponse != null) {
                return validationFailedResponse;
            }
        }
        Optional<Boolean> autoSupportEnabledOption = service.getValue(SettingConstants.AI_AUTO_SUPPORT_ENABLED);
        String issueDescription = request.getMessage();
        try {
            Issue newIssue = createIssue(request);
            request.setIssue(newIssue);
            LOG.trace("New issue created with id {}", newIssue.getId());
            Boolean autoSupportEnabled = autoSupportEnabledOption.orElse(Boolean.FALSE);
            if (autoSupportEnabled && isAutoSupportAvailableForIssue(newIssue)) {
                Map<String, Object> context = getUserContext(request, newIssue);
                Message system = new SystemMessage(systemMessage + "\nUser context:\n" + JsonUtils.convertObjectToJson(context));
                messageHistoryService.addMessages(newIssue.getId(), system, new UserMessage(request.getMessage()));
                boolean isEmail = request.getChatType() == ChatType.EMAIL;
                ChatResponse response = processCourseInfo(newIssue);
                if (response != null) {
                    return response;
                }
                response = processTaskInfo(newIssue);
                if (response != null) {
                    return response;
                }
                String baseText = "We're starting the issue creation process. " +
                        "**Try the suggested tips and let us know: did this help? (yes/no)**\n";
                String llmSupport = getLlmSupport(newIssue, request,
                        isEmail ? "" : baseText,
                        issueDescription);
                if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(newIssue.getRemoteTicketId())) {
                    ticketService.async().addCommentToIssue(newIssue.getRemoteTicketId(), "Issue description: " + issueDescription);
                    ticketService.async().addCommentToIssue(newIssue.getRemoteTicketId(), "LLM: " +
                            StringEscapeUtils.unescapeJava(llmSupport));
                }
                issueDao.updateStatus(newIssue.getId(), IssueStatus.FIRST_SUGGESTION_FEEDBACK_WAITING);
                return buildBotMessageResponse(newIssue, !isEmail
                                ? StringEscapeUtils.escapeJava(llmSupport)
                                : llmSupport, request.getChatType(),
                        request.getChatType().getHolder().llmResponse());
            } else {
                return sendRequestToSupportChannel(request, newIssue, issueDescription, false, true);
            }

        } catch (DataException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
    }

    @Nullable
    private ChatResponse validateChatRequest(Activity activity) {
        String channelId = ChatUtils.extractChannelId(activity);
        Optional<Channel> channelIdById = channelDao.findById(channelId);
        if (channelIdById.isPresent()) {
            return buildBotMessageResponse("Issue can't be created form support channel.",
                    ChatType.BOT_MESSAGE, ChatType.BOT_MESSAGE.getHolder().defaultTemplate());
        }
        String threadId = ChatUtils.extractThreadId(activity);
        Optional<Issue> issueInSupportThread = issueDao.findBySupportThread(threadId);
        if (issueInSupportThread.isPresent()) {
            return buildBotMessageResponse("Issue can't be created in this thread, because it " +
                            "is already assigned to issue " + issueInSupportThread.get().getId(),
                    ChatType.BOT_MESSAGE, ChatType.BOT_MESSAGE.getHolder().defaultTemplate());
        }
        return null;
    }

    private boolean isAutoSupportAvailableForIssue(Issue newIssue) {
        Map<String, Object> meta = newIssue.getMeta();
        String runsIds = (String) meta.get(AiConstants.RUN_IDS);
        if (StringUtils.isBlank(runsIds)) {
            return false;
        }
        String[] ids = runsIds.split(",");
        List<CourseInformationDto> userCourses = getCourseRelatedToRun(ids);
        Optional<Map<String, List<String>>> aliasToTasksOption = service.getValue(SettingConstants.ALIAS_TO_TASKS_TYPE_MAPPING);
        Map<String, List<String>> courseToTask = aliasToTasksOption.orElse(Collections.emptyMap());
        return userCourses.stream()
                .anyMatch(c -> courseToTask.containsKey(c.courseId()));
    }

    private ChatResponse processTaskInfo(Issue newIssue) {
        Map<String, List<TaskInformation>> tasksGroupedByType = getRelatedTasks(newIssue);
        if (tasksGroupedByType == null) {
            return null;
        }

        Integer taskNumber = null; // TODO: implement resolving task from adapter
        String taskClarificationRequest = buildTasksMarkdown(tasksGroupedByType);
        newIssue.setStatus(IssueStatus.TASK_INFO_REQUESTED);
        issueDao.updateStatus(newIssue.getId(), IssueStatus.TASK_INFO_REQUESTED);
        messageHistoryService.addMessages(newIssue.getId(), new AssistantMessage(taskClarificationRequest));
        if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(newIssue.getRemoteTicketId())) {
            ticketService.async().addLabels(newIssue.getRemoteTicketId(), List.of(AiConstants.TicketMarkers.TASK_UNDEFINED));
        }
        return buildBotMessageResponse(newIssue, taskClarificationRequest, newIssue.getIssueSource(),
                newIssue.getIssueSource().getHolder().taskClarificationTemplate(),
                Map.of("tasksGroupedByType", tasksGroupedByType));
    }


    private ChatResponse processCourseInfo(Issue newIssue) {
        Map<String, Object> meta = newIssue.getMeta();
        String runsIds = (String) meta.get(AiConstants.RUN_IDS);
        String[] ids = runsIds.split(",");
        if (ids.length == 1) {
            CourseInformationDto courseRelatedToRun = getCourseRelatedToRuns(ids[0]);
            newIssue.setRunAlias(ids[0]);
            newIssue.setStatus(IssueStatus.TASK_INFO_PENDING);
            newIssue.setCourseAlias(courseRelatedToRun == null ? null : courseRelatedToRun.courseId());
            issueDao.save(newIssue);
            if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(newIssue.getRemoteTicketId())) {
                ticketService.async().ensureComponentExistsAndAssignToIssue(projectForTickets, ids[0],
                        newIssue.getRemoteTicketId());
            }
            return null;
        } else {
            List<CourseInformationDto> courseRelatedToRun = getCourseRelatedToRun(ids);
            String availableRuns = buildAvailableRunsMarkdown(courseRelatedToRun);
            String courseClarificationRequest = "I found several courses assigned to your user. Please indicate which "
                    + "course is relevant to your question **(use only course name)**. " +
                    "Or, if it's a general question, please specify `general`.\n\n"
                    + "### Available Courses:\n" + availableRuns;
            issueDao.save(newIssue);
            newIssue.setStatus(IssueStatus.COURSE_INFO_REQUESTED);
            issueDao.updateStatus(newIssue.getId(), IssueStatus.COURSE_INFO_REQUESTED);
            messageHistoryService.addMessages(newIssue.getId(), new AssistantMessage(courseClarificationRequest));
            if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(newIssue.getRemoteTicketId())) {
                ticketService.async().ensureComponentExistsAndAssignToIssue(projectForTickets, AiConstants.TicketMarkers.RUN_UNDEFINED,
                        newIssue.getRemoteTicketId());
                ticketService.async().setLabels(newIssue.getRemoteTicketId(), List.of(AiConstants.TicketMarkers.TASK_UNDEFINED));
            }
            return buildBotMessageResponse(newIssue, courseClarificationRequest, newIssue.getIssueSource(),
                    newIssue.getIssueSource().getHolder().courseClarificationTemplate(),
                    Map.of("courseRelatedToRun", courseRelatedToRun));
        }
    }

    private void createTicket(Issue newIssue) {
        if (!ticketService.sync().isEnabled()) {
            return;
        }
        Optional<Boolean> aiGenerateTitleOption = service.getValue(SettingConstants.AI_GENERATE_TITLE_ENABLED);
        Boolean aiGenerationEnabled = aiGenerateTitleOption.orElse(Boolean.FALSE);
        String title;
        String msg = newIssue.getUnformattedMsg().trim();
        if (!aiGenerationEnabled) {
            if (msg.length() > 80) {
                title = msg.substring(0, 80);
            } else {
                title = msg;
            }
        } else {
            org.springframework.ai.chat.model.ChatResponse chatResponse = chatClient.call(new Prompt(
                    List.of(TITLE_SYSTEM_MSG, new UserMessage(msg)),
                    azureOpenAiChatOptions));
            title = chatResponse.getResult().getOutput().getText();
        }
        String summary = msg + "\n\nOrigin link: " + newIssue.getOriginMessageLink() + "\n\n Syndi issue id: " + newIssue.getId();
        CreateTicketResponse task
                = ticketService.sync().createIssue(projectForTickets, title, summary, "Task", newIssue.getPriority());
        newIssue.setRemoteTicketId(task.getKey());
        newIssue.setRemoteTicketUrl(ticketBaseUrl + "/browse/" + task.getKey());
        if (StringUtils.isNotBlank(env)) {
            ticketService.async().ensureComponentExistsAndAssignToIssue(projectForTickets, env, task.getKey());
        }
    }

    private Map<String, Object> getUserContext(ChatRequest chatRequest, Issue newIssue) {
        String name = chatRequest.getRequester().getName();
        Map<String, Object> data = new HashMap<>();
        DateFormat df = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
        data.put("current_date", df.format(new Date()));
        data.put("user_name", name);
        Map<String, Object> meta = newIssue.getMeta();
        meta.forEach(
                (k, v) -> {
                    if (!k.equals("request")) {
                        data.put(k, v);
                    }
                }
        );
        return data;
    }

    private Issue createIssue(ChatRequest chatRequest) {
        String issueDescription = chatRequest.getMessage();
        Issue newIssue = new Issue();
        String id = "ai-" + RandomStringUtils.random(10, true, true);
        Activity activity = chatRequest.getActivity();
        newIssue.setId(id);
        newIssue.setLangCode(chatRequest.getLangCode());
        newIssue.setRequestTreadId(activity == null ? null : activity.getConversation().getId());
        newIssue.setProcessing(true);
        issueDao.save(newIssue);
        fillCreator(chatRequest, newIssue);
        long creationTime = System.currentTimeMillis();
        newIssue.setCreationTime(creationTime);
        newIssue.setUnformattedMsg(issueDescription);
        newIssue.setExtendedDescription(issueDescription);
        newIssue.setModificationTime(creationTime);
        newIssue.setPriority(chatRequest.getType().getTicketPriority());
        newIssue.setStatus(IssueStatus.COURSE_INFO_PENDING);
        newIssue.setSmartReplyProcess(true);
        newIssue.setIssueSource(chatRequest.getChatType());
        Map<String, String> additionalRequesterInfo = getAdditionalUserInfo(chatRequest);
        Map<String, Object> meta = new HashMap<>();
        newIssue.setMeta(meta);
        if (chatRequest.getSubject() != null) {
            newIssue.setSubject(chatRequest.getSubject());
        }
        meta.putAll(additionalRequesterInfo);
        try {
            if (activity != null) {
                meta.put("request", ChatUtils.ACTIVITY_MAPPER.writeValueAsString(activity));
                String url = ChatUtils.fillMsgUrl(activity);
                newIssue.setOriginMessageLink(url);
            }
        } catch (JsonProcessingException e) {
            LOG.error("Failed to covert activity to json for issue {}", id);
        } catch (Exception e) {
            LOG.error("Failed to get issue thread link {}", id); // may be ok for private channels
        }
        meta = filterUserRuns(meta);
        newIssue.setHistoryMarks(Collections.singletonList(
                new HistoryMark(creationTime, "Issue created by " + newIssue.getCreator().getName())
        ));
        createTicket(newIssue);
        return issueDao.save(newIssue);
    }

    private Map<String, Object> filterUserRuns(Map<String, Object> meta) {
        String runs = (String) meta.get(AiConstants.RUN_IDS);
        if (StringUtils.isBlank(runs)) {
            return meta;
        }
        List<String> ids = Arrays.stream(runs.split(","))
                .map(String::trim)
                .toList();
        List<TenantSettings> tenantSettingsList = tenantSettingsDao.findForTenants(ids);

        String availableRuns = tenantSettingsList.stream()
                .filter(s -> CollectionUtils.isNotEmpty(s.getValue()))
                .map(s -> {
                    String course = (String) s.getValue().get("course_id");
                    Optional<Course> courseOptional = courseDao.findByCourseId(course);
                    if (courseOptional.isEmpty()) {
                        return new CourseInformationDto(s, null, null);
                    }
                    return new CourseInformationDto(s, courseOptional.get().getId(), courseOptional.get().getName());
                })
                .filter(c -> c.courseId() != null)
                .filter(this::isRunAvailable)
                .collect(Collectors.toMap(
                        CourseInformationDto::courseId, Function.identity(),
                        BinaryOperator.maxBy(Comparator.comparing(c -> getRunStartDate(c.runSetting())))))
                .values().stream()
                .map(c -> c.runSetting().getTenant())
                .collect(Collectors.joining(", "));
        meta.put(AiConstants.RUN_IDS, availableRuns);
        return meta;
    }

    private boolean isRunAvailable(CourseInformationDto courseInformationDto) {
        TenantSettings runSetting = courseInformationDto.runSetting();
        if (runSetting == null || runSetting.getValue() == null) {
            return false;
        }

        Map<String, Object> valueMap = runSetting.getValue();

        try {
            String startDateStr = (String) valueMap.get("run_start_date");
            String endDateStr = (String) valueMap.get("run_end_date");

            if (startDateStr == null || endDateStr == null) {
                return false;
            }

            LocalDate startDate = LocalDate.parse(startDateStr, FORMATTER);
            LocalDate endDate = LocalDate.parse(endDateStr, FORMATTER);
            LocalDate today = LocalDate.now();

            return (today.isEqual(startDate) || today.isAfter(startDate))
                    && (today.isEqual(endDate) || today.isBefore(endDate));
        } catch (Exception e) {
            LOG.error("Failed to parse run_start_date/run_end_date");
            return false;
        }
    }


    private static void fillCreator(ChatRequest dto, Issue newIssue) {
        AadEntry creator;
        if (dto.getChatType() == ChatType.BOT_MESSAGE) {
            ChannelAccount from = dto.getActivity().getFrom();
            creator = new AadEntry(from.getId(), from.getName(), from.getAadObjectId(),
                    from.getRole() != null ? from.getRole().name() : null, null);
        } else {
            User requester = dto.getRequester();
            creator = new AadEntry(null, requester.getName(), null,
                    null, requester.getEmail());
        }
        newIssue.setCreator(creator);
    }

    private Map<String, String> getAdditionalUserInfo(ChatRequest request) {
        Map<String, String> infoMap = new HashMap<>();
        if (request.getChatType() == ChatType.BOT_MESSAGE) {
            Optional<String> domain = service.getValue(SettingConstants.SUPPORT_EMAIL_DOMAIN);
            if (domain.isEmpty()) {
                return infoMap;
            }
            String email = request.getActivity().getFrom().getName().replace(" ", "_").toLowerCase() + "@" + domain.get();
            infoMap.putAll(informationAggregator.provideInfo(new UserDataDto(email)));
            infoMap.put("email", email);
        } else {
            String email = request.getRequester().getEmail();
            if (email == null) {
                return infoMap;
            }
            infoMap.putAll(informationAggregator.provideInfo(new UserDataDto(email.toLowerCase())));
            infoMap.put("email", email);
        }
        return infoMap;
    }

    private static LocalDate getRunStartDate(TenantSettings runSetting) {
        try {
            String startDateStr = (String) runSetting.getValue().get("run_start_date");
            if (startDateStr != null) {
                return LocalDate.parse(startDateStr, FORMATTER);
            }
        } catch (Exception e) {
            LOG.error("Failed to parse run_start_date for tenant: {}", runSetting.getTenant());
        }
        return LocalDate.MIN;// the earliest date will always lose to valid dates
    }

    private String buildAvailableRunsMarkdown(List<CourseInformationDto> runs) {
        if (runs == null || runs.isEmpty()) return "_(no courses found)_";
        return runs.stream()
                .map(c -> "- **" + c.courseId() + "**: " + c.courseName())
                .collect(Collectors.joining("\n"));
    }
}
