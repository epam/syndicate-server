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
import com.microsoft.bot.schema.Attachment;
import io.maestro3.sdk.internal.util.CollectionUtils;
import io.maestro3.sdk.internal.util.JsonUtils;
import org.apache.commons.text.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.azure.openai.AzureOpenAiChatModel;
import org.springframework.ai.azure.openai.AzureOpenAiChatOptions;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import team.syndicate.core.command.exception.DataException;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.dao.IssueDao;
import team.syndicate.core.dao.SupportScheduleDao;
import team.syndicate.core.model.AadEntry;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.ChatType;
import team.syndicate.core.model.ImageAttachment;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.core.model.SupportedLanguage;
import team.syndicate.core.model.TaskInformation;
import team.syndicate.core.model.TaskInformationExtended;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.model.UserDataDto;
import team.syndicate.core.service.IExternalUserInformationAggregator;
import team.syndicate.core.service.ILocalTeamsTemplateRenderingEngine;
import team.syndicate.core.service.IMessageHistoryService;
import team.syndicate.core.service.ISimilaritySearcher;
import team.syndicate.core.service.ITaskInformationService;
import team.syndicate.core.service.ITicketServiceFactory;
import team.syndicate.core.service.notifier.IResponseNotifier;
import team.syndicate.core.service.notifier.ITeamsBotAdapter;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.core.utils.ChatResponseUtils;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.core.vector.model.VectorDocumentModel;
import team.syndicate.dao.repository.ICourseDao;
import team.syndicate.dao.repository.ITenantSettingsDao;
import team.syndicate.entity.db.course.Course;
import team.syndicate.entity.db.setting.TenantSettings;
import team.syndicate.integration.component.msteams.MsTeamsUtils;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.utils.StringUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 03/08/2025
 */
public abstract class AbstractIssueProcessor {
    private final Logger LOG = LoggerFactory.getLogger(this.getClass());
    private static final String BASE_SUMMARY = """
            Origin link: %s
            Support link: %s
            Syndi issue id: %s
            
            """;
    protected final ITicketServiceFactory ticketService;
    protected final String projectForTickets;
    protected final String env;
    protected final IMessageHistoryService messageHistoryService;
    protected final AzureOpenAiChatModel chatClient;
    protected final AzureOpenAiChatOptions defaultOpenAiChatOptions;
    protected final IssueDao issueDao;
    protected final SupportScheduleDao supportScheduleDao;
    protected final ChannelDao channelDao;
    protected final ILocalTeamsTemplateRenderingEngine templateEngine;
    protected final IResponseNotifier responseNotifier;
    protected final ISettingService service;
    protected final IExternalUserInformationAggregator informationAggregator;
    protected final String systemEmailMessage;
    protected final String botTenantId;
    protected final ITeamsBotAdapter<TeamsResponse> botAdapter;
    protected final ITaskInformationService taskInformationService;
    protected final String userMessage;
    protected final String taskInformationTemplate;
    protected final String channelRequest;
    protected final ISimilaritySearcher similaritySearcher;
    protected final AzureOpenAiChatOptions azureOpenAiGenerationOptions;
    protected final ITenantSettingsDao tenantSettingsDao;
    protected final ICourseDao courseDao;


    protected final String botName;
    protected final String botEmail;
    protected final String baseChannel;

    public AbstractIssueProcessor(ITicketServiceFactory ticketService, String projectForTickets,
                                  IMessageHistoryService messageHistoryService,
                                  AzureOpenAiChatModel chatClient, String defaultOpenAiChatOptions,
                                  IssueDao issueDao, SupportScheduleDao supportScheduleDao,
                                  ChannelDao channelDao, ILocalTeamsTemplateRenderingEngine templateEngine,
                                  IResponseNotifier responseNotifier, ISettingService service,
                                  IExternalUserInformationAggregator informationAggregator,
                                  String botTenantId, ITeamsBotAdapter<TeamsResponse> botAdapter,
                                  ITaskInformationService taskInformationService, String botName,
                                  ISimilaritySearcher similaritySearcher, String generationDeployment,
                                  ITenantSettingsDao tenantSettingsDao, ICourseDao courseDao, String botEmail,
                                  String baseChannel, String env) {
        this.baseChannel = baseChannel;
        this.env = env;
        this.ticketService = ticketService;
        this.projectForTickets = projectForTickets;
        this.messageHistoryService = messageHistoryService;
        this.tenantSettingsDao = tenantSettingsDao;
        this.courseDao = courseDao;
        this.chatClient = chatClient;
        this.channelRequest = templateEngine.loadTemplate(AiConstants.Templates.Teams.SELECT_CHANNEL_TEMPLATE);
        this.userMessage = templateEngine.loadTemplate(AiConstants.Templates.Teams.RAG_USER_TEMPLATE);
        this.taskInformationTemplate = templateEngine.loadTemplate(AiConstants.Templates.Teams.SYSTEM_TASK_INFORMATION);
        this.systemEmailMessage = templateEngine.loadTemplate(AiConstants.Templates.Teams.SYSTEM_EMAIL_FORMATTING);
        this.similaritySearcher = similaritySearcher;
        this.azureOpenAiGenerationOptions = AzureOpenAiChatOptions.builder()
                .deploymentName(generationDeployment)
                .build();
        this.defaultOpenAiChatOptions = AzureOpenAiChatOptions.builder()
                .deploymentName(defaultOpenAiChatOptions)
                .build();
        this.issueDao = issueDao;
        this.supportScheduleDao = supportScheduleDao;
        this.channelDao = channelDao;
        this.templateEngine = templateEngine;
        this.responseNotifier = responseNotifier;
        this.service = service;
        this.informationAggregator = informationAggregator;
        this.botTenantId = botTenantId;
        this.botAdapter = botAdapter;
        this.taskInformationService = taskInformationService;
        this.botName = botName;
        this.botEmail = botEmail;
    }


    protected String getLlmSupport(Issue issue, ChatRequest chatRequest, String baseText, String request) {
        PromptTemplate userTemplate = new PromptTemplate(userMessage);
        userTemplate.add("question", request);
        if (CollectionUtils.isNotEmpty(chatRequest.getImagesAttachments())) {
            String imageDescriptions = chatRequest.getImagesAttachments().stream()
                    .map(p -> "image_description:\n" + p.getDescription())
                    .collect(Collectors.joining("\n"));
            userTemplate.add("images", imageDescriptions);
        } else {
            userTemplate.add("images", "");
        }
        List<Message> messages = messageHistoryService.getMessages(issue.getId());
        messages.add(getTaskClarificationTemplate(issue, request));
        messages.add(userTemplate.createMessage());
        if (issue.getIssueSource() == ChatType.EMAIL) {
            messages.add(new SystemMessage(systemEmailMessage));
        }
        SupportedLanguage langCode = issue.getLangCode();
        messages.add(new SystemMessage("Please use %s as main language for response generation.".formatted(
                langCode != null ? langCode.getCode() : SupportedLanguage.ENGLISH.getCode())));
        org.springframework.ai.chat.model.ChatResponse chatResponse = chatClient.call(
                new Prompt(messages, azureOpenAiGenerationOptions));
        String aiResponse = chatResponse.getResult().getOutput().getText();
        messageHistoryService.addMessages(issue.getId(),
                userTemplate.createMessage(),
                chatResponse.getResult().getOutput());
        return baseText + aiResponse;
    }

    private Message getTaskClarificationTemplate(Issue issue, String request) {
        PromptTemplate promptTemplate = new PromptTemplate(taskInformationTemplate);
        Optional<Boolean> value = service.getValue(SettingConstants.VECTOR_STORE_CONFIGURED);
        Optional<Boolean> maintenance = service.getValue(SettingConstants.MAINTENANCE_ENABLED);
        String documents = value.isPresent() && value.get() ? findRelatedDocuments(issue.getLangCode(), request) : "";
        if (maintenance.isPresent() && maintenance.get()) {
            documents = documents + "\n\n All platform is under maintenance. This can be a reason for different problems.";
        }
        promptTemplate.add("documents", documents);

        Integer taskId = issue.getTaskId();

        TaskInformationExtended taskInformation = (taskId != null)
                ? taskInformationService.getTaskInformationByCourse(issue.getTaskType(), taskId)
                : null;

        String instructions = (taskInformation != null) ? taskInformation.getInstructions() : "";
        String guidelines = (taskInformation != null) ? taskInformation.getComment() : "";
        String definition = (taskInformation != null) ? taskInformation.getDefinition() : "";

        promptTemplate.add("task_instructions", instructions);
        promptTemplate.add("task_guidelines", guidelines);
        promptTemplate.add("task_definition", definition);
        return new SystemMessage(promptTemplate.render());
    }

    private String findRelatedDocuments(SupportedLanguage langCode, String message) {
        if (langCode != null && langCode != SupportedLanguage.ENGLISH) {
            message = translateToEng(message);
        }
        List<VectorDocumentModel> vectorDocumentModels = similaritySearcher.findFor(message);
        return vectorDocumentModels == null
                ? ""
                : vectorDocumentModels.stream()
                .map(VectorDocumentModel::text)
                .collect(Collectors.joining("\n"));
    }

    private String translateToEng(String message) {
        Prompt prompt = new Prompt(List.of(
                new SystemMessage("Translate the following message to English. "
                        + "Use only the plain text without any additional information or formatting"),
                new UserMessage(message)
        ));
        org.springframework.ai.chat.model.ChatResponse response = chatClient.call(prompt);
        return response.getResult().getOutput().getText();
    }

    private Prompt getPrompt(String message, Collection<Channel> channels) {
        PromptTemplate userTemplate = new PromptTemplate(channelRequest);
        userTemplate.add("question", message);
        if (CollectionUtils.isNotEmpty(channels)) {
            userTemplate.add("channels", channels.stream()
                    .map(c -> String.format("Channel name is %s. Channel description is '%s' \n\n",
                            c.getName(), c.getDescription()))
                    .collect(Collectors.joining())
            );
        } else {
            userTemplate.add("channels", "");
        }
        Message userTemplateMessage = userTemplate.createMessage();
        return new Prompt(userTemplateMessage,
                defaultOpenAiChatOptions);
    }

    protected ChatResponse sendRequestToSupportChannel(ChatRequest request, Issue issue, String message,
                                                       boolean generateExtendedDescription, boolean initLabels) {
        LOG.trace("Preparing request for support team");
        issue.setStatus(IssueStatus.WAITING);
        if (generateExtendedDescription) {
            issue.setExtendedDescription(getIssueSummary(issue));
        }
        String channelName = extractChannelName(issue);
        issue.setChannelName(channelName);
        issue.setInitialChannelName(channelName);
        issue.setSmartReplyProcess(false);
        issueDao.save(issue);
        if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(issue.getRemoteTicketId())) {
            if (initLabels) {
                ticketService.async().setLabels(issue.getRemoteTicketId(), List.of(AiConstants.TicketMarkers.NOT_SOLVED_SYNDI));
            } else {
                ticketService.async().addLabels(issue.getRemoteTicketId(), List.of(AiConstants.TicketMarkers.NOT_SOLVED_SYNDI));
            }
            ticketService.async().addCommentToIssue(issue.getRemoteTicketId(), issue.getCreator().getName() + ": " + message);
            if (generateExtendedDescription) {
                String baseSummary = BASE_SUMMARY.formatted(issue.getOriginMessageLink(), getSupportLink(issue.getSupportTreadId()), issue.getId());
                ticketService.async().updateDescription(issue.getRemoteTicketId(), baseSummary + issue.getExtendedDescription());
            }
        }
        Set<AadEntry> supportUsers = supportScheduleDao.getCurrentSupport(issue.getChannelName());
        boolean supportAvailable = !supportUsers.isEmpty();
        Optional<Channel> channel = channelDao.findChannelByName(issue.getChannelName());
        Collection<Channel> channels = channelDao.listChannels();
        String template = getTemplate(issue, channels, supportUsers);
        Map<String, Object> params = prepareParams(issue, supportUsers);
        String renderedTemplate = templateEngine.renderTemplate(template, params);
        ChatResponse chatResponse = getChatResponse(issue, channel, renderedTemplate, params, request);
        LOG.trace("Sending request to support channel {}", channel.orElse(new Channel()).getName());
        ChatRequest chatRequest = new ChatRequest(request);
        chatRequest.setUpdateEvent(false);
        responseNotifier.send(chatRequest, chatResponse);
        String resultText = "The issue with id " + issue.getId() + " has been successfully created and sent to support. " +
                (supportAvailable ? "" : "No one from the support team is available at the moment, you will be contacted as soon as the shift starts. ") +
                "You will be notified when the issue changes its status.\n " +
                "Please note, that all messages to " + botName + " in this thread will be redirected to support team as part of the issue.\n";
        if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(issue.getRemoteTicketId())) {
            LOG.trace("Ticket service available. Adding system message");
            ticketService.async().addCommentToIssue(issue.getRemoteTicketId(), "System: " + resultText);
            if (initLabels) {
                ticketService.async().addLabels(issue.getRemoteTicketId(), List.of(AiConstants.TicketMarkers.TASK_UNDEFINED));
                addComponentsToTickets(issue);
            }
        }
        LOG.trace("Support request successfully processed");
        Map<String, Object> model = new HashMap<>();
        model.put("issueId", issue.getId());
        model.put("supportAvailable", supportAvailable);
        model.put("botName", botName);
        model.put("botEmail", botEmail);
        return buildBotMessageResponse(issue, resultText, request.getChatType(),
                request.getChatType()
                        .getHolder()
                        .directToSupportTemplate(), model);
    }

    private void addComponentsToTickets(Issue issue) {
        String runs = (String) issue.getMeta().get(AiConstants.RUN_IDS);
        if (StringUtils.isNotBlank(runs)) {
            List<String> ids = Arrays.stream(runs.split(","))
                    .map(String::trim)
                    .toList();
            for (String id : ids) {
                ticketService.async().ensureComponentExistsAndAssignToIssue(projectForTickets, id, issue.getRemoteTicketId());
            }
        } else {
            ticketService.async().ensureComponentExistsAndAssignToIssue(projectForTickets,
                    AiConstants.TicketMarkers.RUN_UNDEFINED, issue.getRemoteTicketId());
        }
    }

    private String getIssueSummary(Issue issue) {
        LOG.trace("Generation issue summary");

        List<Message> messages = messageHistoryService.getMessages(issue.getId());
        messages.add(new SystemMessage(
                "Compose information about issue and provide short summary for support team."
                        + "Use all user messages for analyzation and summarization."));
        org.springframework.ai.chat.model.ChatResponse chatResponse = chatClient.call(new Prompt(messages, defaultOpenAiChatOptions));
        return chatResponse.getResult().getOutput().getText();
    }

    private String getSupportLink(String supportId) {
        if (StringUtils.isBlank(supportId)) {
            return "";
        }
        String[] parts = supportId.split(";messageid=");
        return MsTeamsUtils.buildMsgUrl(parts[0], parts[1]);
    }


    private ChatResponse getChatResponse(Issue issue, Optional<Channel> channel, String renderedTemplate,
                                         Map<String, Object> params, ChatRequest request) {
        String serviceUrl = request.getActivity() != null
                ? request.getActivity().getServiceUrl()
                : AiConstants.DEFAULT_TEAMS_SERVICE_URL_PATTERN.formatted(botTenantId);
        Channel supportChannel = channel.orElseThrow(() -> new DataException("Failed to find general channel for support team"));
        String messageLink = supportChannel.getMessageLink();
        return TeamsResponse.withCallback(renderedTemplate, params,
                messageLink, renderedTemplate, supportChannel.getTargetChannelId(),
                resourceResponse -> {
                    String id = resourceResponse.getId();
                    issueDao.updateSupportTreadId(issue.getId(), id);
                    if (ticketService.sync().isEnabled()) {
                        String baseSummary = BASE_SUMMARY.formatted(issue.getOriginMessageLink(),
                                getSupportLink(id), issue.getId());
                        ticketService.async().updateDescription(issue.getRemoteTicketId(), baseSummary + issue.getExtendedDescription());
                    }
                    resendAttachmentsToThread(issue, id, resourceResponse.getActivityId(), serviceUrl, request);
                });
    }

    private String getTemplate(Issue newIssue, Collection<Channel> channels, Set<AadEntry> support) {
        String template = templateEngine.loadTemplate(AiConstants.Templates.Teams.MS_TEAMS_CREATE_ISSUE);
        Map<String, String> params = new LinkedHashMap<>();
        params.put("Creator", newIssue.getCreator().getName());
        params.put("Issue ID", newIssue.getId());
        params.put("Issue source", newIssue.getIssueSource().name());
        params.put("Created at", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX")
                .format(new Date(newIssue.getCreationTime())));
        params.put("Available channels", channels.stream()
                .map(Channel::getName)
                .collect(Collectors.joining(", ")));
        params = fillAdditionalUserInfo(params, newIssue);
        List<MsTeamsUtils.TableRow> rows = new ArrayList<>();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            MsTeamsUtils.TableRow row = new MsTeamsUtils.TableRow();
            MsTeamsUtils.TableCell firstCell = new MsTeamsUtils.TableCell();
            MsTeamsUtils.TableCell secondCell = new MsTeamsUtils.TableCell();
            MsTeamsUtils.TableItem firstItem = new MsTeamsUtils.TableItem(entry.getKey(), true);
            MsTeamsUtils.TableItem secondItem = new MsTeamsUtils.TableItem(entry.getValue(), false);
            firstCell.getItems().add(firstItem);
            secondCell.getItems().add(secondItem);
            row.getCells().add(firstCell);
            row.getCells().add(secondCell);
            rows.add(row);
        }
        template = template.replace("$TABLE", JsonUtils.convertObjectToJson(rows));
        template = template.replace("$MENTIONS", getSupportMentions(support));
        return template;
    }

    private Map<String, String> fillAdditionalUserInfo(Map<String, String> params, Issue newIssue) {
        String name = newIssue.getCreator().getName();
        Optional<String> domain = service.getValue(SettingConstants.SUPPORT_EMAIL_DOMAIN);
        if (domain.isEmpty()) {
            return params;
        }
        String email = name.replace(" ", "_").toLowerCase() + "@" + domain.get();
        Map<String, String> aggregatedParams = informationAggregator.provideInfo(new UserDataDto(email));
        String ids = aggregatedParams.get(AiConstants.RUN_IDS);
        if (io.maestro3.sdk.internal.util.StringUtils.isNotBlank(ids)) {
            params.put("Related runs", ids);
            params.put("Related course", newIssue.getCourseAlias());
        }
        return params;
    }

    private CharSequence getSupportMentions(Set<AadEntry> support) {
        List<Map> mentions = new ArrayList<>();
        for (AadEntry aadEntry : support) {
            Map<String, Object> map = new HashMap<>();
            map.put("type", "mention");
            map.put("text", "<at>" + aadEntry.getName() + "</at>");
            map.put("mentioned", Map.of("id", aadEntry.getId(),
                    "name", aadEntry.getName()));
            mentions.add(map);
        }
        return JsonUtils.convertObjectToJson(mentions);
    }

    private Map<String, Object> prepareParams(Issue newIssue, Set<AadEntry> support) {
        Map<String, Object> params = new HashMap<>();
        String mentions = support.isEmpty()
                ? "No one is on duty"
                : support.stream()
                .map(e -> "<at>" + e.getName() + "</at>")
                .collect(Collectors.joining(", "));
        params.put("title", "New issue from user " + newIssue.getCreator().getName());
        params.put("description", StringEscapeUtils.escapeJava(
                StringUtils.isBlank(newIssue.getExtendedDescription())
                        ? newIssue.getUnformattedMsg()
                        : newIssue.getExtendedDescription()));
        params.put("messageUrl", StringUtils.isNotBlank(newIssue.getOriginMessageLink()) ? newIssue.getOriginMessageLink() : "");
        params.put("ticketUrl", StringUtils.isNotBlank(newIssue.getRemoteTicketUrl()) ? newIssue.getRemoteTicketUrl() : "");
        params.put("mentions", mentions);
        return params;
    }

    private void resendAttachmentsToThread(Issue issue, String threadId, String activityId, String serviceUrl, ChatRequest request) {
        try {
            if (request.getChatType() == ChatType.BOT_MESSAGE) {
                Map<String, Object> meta = issue.getMeta();
                String originRequest = (String) meta.get("request");
                Activity originActivity = ChatUtils.ACTIVITY_MAPPER.readValue(originRequest, Activity.class);
                List<Attachment> attachments = originActivity.getAttachments();
                List<String> images = attachments.stream()
                        .filter(a -> a.getContentType().contains("image"))
                        .map(Attachment::getContentUrl)
                        .filter(contentUrl -> !contentUrl.contains("personal-expressions"))
                        .toList();
                if (!images.isEmpty()) {
                    botAdapter.downloadAndPublishImageAttachmentToThread(activityId, images, serviceUrl,
                            threadId);
                }
            } else if (request.getChatType() == ChatType.EMAIL) {
                List<ImageAttachment> imagesAttachments = request.getImagesAttachments();
                if (imagesAttachments != null && !imagesAttachments.isEmpty()) {
                    List<byte[]> contentList = imagesAttachments.stream()
                            .map(ImageAttachment::getContent)
                            .filter(content -> content != null && content.length > 0)
                            .collect(Collectors.toList());
                    if (!contentList.isEmpty()) {
                        LOG.trace("Publishing {} image attachment(s) to Teams thread {}", contentList.size(), threadId);
                        botAdapter.publishImageAttachmentToThread(request.getId(), contentList, serviceUrl, threadId);
                    }
                }
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    protected ChatResponse buildBotMessageResponse(Issue issue, String response, ChatType chatType,
                                                   String template, Map<String, Object> placeholders) {
        response = StringEscapeUtils.escapeJava(response);
        String remainder = chatType.getRemainder(botName);
        Map<String, Object> dataForTemplate = new HashMap<>(placeholders);
        dataForTemplate.put("response", response);
        dataForTemplate.put("botName", botName);
        dataForTemplate.put("remainder", remainder);
        dataForTemplate.put("actionId", UUID.randomUUID().toString());
        if (issue != null) {
            issue.setWizardId(UUID.randomUUID().toString());
            issueDao.updateWizardId(issue.getId(), issue.getWizardId());
            dataForTemplate.put("wizardId", issue.getWizardId());
        }
        return ChatResponseUtils.botMessageWithTemplate(response, dataForTemplate, template, chatType);
    }

    protected Map<String, List<TaskInformation>> getRelatedTasks(Issue newIssue) {
        List<TaskInformation> availableTasks = taskInformationService.getCourseInformationMeta(newIssue.getCourseAlias());

        if (CollectionUtils.isEmpty(availableTasks)) {
            return null;
        }

        return availableTasks.stream()
                .collect(Collectors.groupingBy(
                        TaskInformation::getType,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparing(TaskInformation::getNumber))
                                        .collect(Collectors.toList())
                        )
                ));
    }

    protected String buildTasksMarkdown(Map<String, List<TaskInformation>> tasksGroupedByType) {
        StringBuilder markdownBuilder = new StringBuilder(
                "I found several tasks available for your user. Please indicate which " +
                        "task is relevant to your question **(use task name)**. Here is the list of tasks you are assigned to:\n\n"
        );

        if (tasksGroupedByType == null || tasksGroupedByType.isEmpty()) {
            return markdownBuilder.append("_(no tasks found)_").toString();
        }

        for (Map.Entry<String, List<TaskInformation>> entry : tasksGroupedByType.entrySet()) {
            markdownBuilder.append("### Task type: **").append(entry.getKey()).append("**\n");
            List<TaskInformation> tasks = entry.getValue();
            if (tasks == null || tasks.isEmpty()) {
                markdownBuilder.append("- _(empty)_\n\n");
                continue;
            }
            for (TaskInformation task : tasks) {
                if (task == null) continue;
                String name = task.getName();
                markdownBuilder.append("- ").append(name == null ? "(unnamed task)" : name).append("\n");
            }
            markdownBuilder.append("\n");
        }
        return markdownBuilder.toString();
    }

    protected CourseInformationDto getCourseRelatedToRuns(String runId) {
        List<CourseInformationDto> courseInformationDtos = getCourseRelatedToRun(new String[]{runId});
        return courseInformationDtos.isEmpty() ? null : courseInformationDtos.getFirst();
    }

    protected List<CourseInformationDto> getCourseRelatedToRun(String[] runIds) {
        List<TenantSettings> tenantSettingsList = tenantSettingsDao.findForTenants(Arrays.stream(runIds)
                .map(String::trim)
                .toList());
        return tenantSettingsList.stream()
                .filter(s -> CollectionUtils.isNotEmpty(s.getValue()))
                .map(s -> {
                    String course = (String) s.getValue().get("course_id");
                    Optional<Course> courseOptional = courseDao.findByCourseId(course);
                    if (courseOptional.isEmpty()) {
                        return new CourseInformationDto(s, null, null);
                    }
                    return new CourseInformationDto(s, courseOptional.get().getId(), courseOptional.get().getName());
                })
                .filter(i -> i.courseId() != null)
                .collect(Collectors.toList());
    }

    private String extractChannelName(Issue issue) {
        Optional<Map<String, String>> courseToChannelOpt =
                service.getValue(SettingConstants.AI_COURSE_TO_CHANNEL_MAPPING);
        if (courseToChannelOpt.isPresent()) {
            Map<String, String> courseToChannel = courseToChannelOpt.get();
            if (!courseToChannel.isEmpty()) {
                String courseAlias = issue.getCourseAlias();
                if (StringUtils.isNotBlank(courseAlias)) {
                    String channel = courseToChannel.get(courseAlias);
                    if (StringUtils.isNotBlank(channel)) {
                        return channel;
                    }
                }
            }
        }

        Optional<Boolean> aiChooseChannel = service.getValue(SettingConstants.AI_CHOOSE_CHANNEL_ENABLE);
        Collection<Channel> channels = channelDao.listChannels();
        if (aiChooseChannel.orElse(Boolean.FALSE)) {
            org.springframework.ai.chat.model.ChatResponse chatResponse = chatClient.call(getPrompt(issue.getExtendedDescription(), channels));
            String aiResponse = chatResponse.getResult().getOutput().getText();
            String escapedText = StringEscapeUtils.escapeJava(aiResponse);
            boolean channelExist = channels.stream().anyMatch(c -> c.getName().equalsIgnoreCase(escapedText));
            return channelExist ? escapedText : baseChannel;
        }
        return baseChannel;
    }


    protected ChatResponse buildBotMessageResponse(Issue issue, String response, ChatType chatType,
                                                   String template) {
        return buildBotMessageResponse(issue, response, chatType, template, Collections.emptyMap());
    }

    protected ChatResponse buildBotMessageResponse(String response, ChatType chatType,
                                                   String template) {
        return buildBotMessageResponse(null, response, chatType, template, Collections.emptyMap());
    }

    public record CourseInformationDto(TenantSettings runSetting,
                                       String courseId,
                                       String courseName) {
    }

    public record TaskInformationDto(Integer number, String name, String type) {
    }

}
