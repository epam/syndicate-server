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

package team.syndicate.core.service.impl;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.microsoft.bot.schema.Activity;
import com.microsoft.bot.schema.Attachment;
import com.microsoft.bot.schema.ChannelAccount;
import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.azure.openai.AzureOpenAiChatModel;
import org.springframework.ai.azure.openai.AzureOpenAiChatOptions;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.Media;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.exception.UnknownUserException;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.dao.IssueDao;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatType;
import team.syndicate.core.model.ImageAttachment;
import team.syndicate.core.model.IncomingEvent;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.core.model.ProcessorRequest;
import team.syndicate.core.model.ProcessorType;
import team.syndicate.core.model.SkipProcessingResult;
import team.syndicate.core.model.SupportedLanguage;
import team.syndicate.core.model.TeamsEvent;
import team.syndicate.core.service.IEventRequestMapper;
import team.syndicate.core.service.notifier.ITeamsBotAdapter;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.core.utils.RetryUtils;
import team.syndicate.entity.db.user.User;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.management.service.IUserService;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.StringUtils;

import java.io.ByteArrayInputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
public class TeamsEventRequestMapper implements IEventRequestMapper {
    private static final SystemMessage IMAGE_SYSTEM_MESSAGE = new SystemMessage("Provide full detailed description of the provided image. " +
            "You description will be used for rag context data");
    private static final Logger LOG = LoggerFactory.getLogger(TeamsEventRequestMapper.class);
    private static final Cache<String, String> CACHE = CacheBuilder.newBuilder()
            .expireAfterWrite(Duration.ofHours(5))
            .maximumSize(1000)
            .build();

    private final AzureOpenAiChatOptions imageOption;
    private final IUserService userService;
    private final String botName;
    private final ITeamsBotAdapter botAdapter;
    private final ISettingService service;
    private final AzureOpenAiChatModel azureOpenAiChatModel;
    private final IssueDao issueDao;
    private final ChannelDao channelDao;

    @Autowired
    public TeamsEventRequestMapper(IUserService userService, @Value("${ms.teams.bot.name}") String botName,
                                   @Value("${spring.ai.azure.openai.chat.options.image-deployment}") String deploymentImageRecognition,
                                   ITeamsBotAdapter botAdapter, ISettingService service,
                                   AzureOpenAiChatModel azureOpenAiChatModel, IssueDao issueDao, ChannelDao channelDao) {
        this.userService = userService;
        this.botName = botName;
        this.botAdapter = botAdapter;
        this.service = service;
        this.imageOption = AzureOpenAiChatOptions.builder()
                .deploymentName(deploymentImageRecognition)
                .build();
        this.azureOpenAiChatModel = azureOpenAiChatModel;
        this.issueDao = issueDao;
        this.channelDao = channelDao;
    }

    @Override
    public boolean supports(IncomingEvent event) {
        return event instanceof TeamsEvent;
    }

    @Override
    public ProcessorRequest getRequest(IncomingEvent event) {
        if (!(event instanceof TeamsEvent teamsEvent)) {
            throw new IllegalArgumentException("Incoming event is not an instance of TeamsEvent");
        }
        LOG.info("Processing TeamsEvent");
        return getTeamsProcessorRequest(teamsEvent);
    }

    private SkipProcessingResult shouldSkipProcessing(ChatRequest chatRequest, TeamsEvent teamsEvent) {
        if (Objects.requireNonNull(teamsEvent.getType()) == ChatType.BOT_MESSAGE) {
            if (isEditMessage(teamsEvent)) {
                return new SkipProcessingResult(true, "Got edit message event, skipping");
            }
            if (StringUtils.isBlank(chatRequest.getMessage())) {
                return new SkipProcessingResult(true, "Get message without text, skipping");
            }
            if (isDuplicatedSubmitAction(teamsEvent.getActivity())) {
                return new SkipProcessingResult(true, "Duplicated submit action, skipping");
            }
            return new SkipProcessingResult(false, null);
        }
        return new SkipProcessingResult(true, "Unsupported activity type: " + teamsEvent.getType());
    }

    private boolean isDuplicatedSubmitAction(Activity activity) {
        Map<String, Object> value = (Map<String, Object>) activity.getValue();
        if (value != null && value.containsKey("actionId")) {
            String actionId = (String) value.get("actionId");
            Object previous = CACHE.asMap().putIfAbsent(actionId, actionId);
            return previous != null;
        }
        return false;
    }

    private ProcessorRequest getTeamsProcessorRequest(TeamsEvent teamsEvent) {
        try {
            Activity activity = teamsEvent.getActivity();
            LOG.info("Mapping activity");
            ChannelAccount from = activity.getFrom();
            User user = extractUser(from);
            boolean submitActivity = isSubmitActivity(activity);
            if (submitActivity) {
                Map<String, Object> value = (Map<String, Object>) activity.getValue();
                if (value.containsKey("select")) {
                    String selectText = (String) value.get("select");
                    activity.setText(selectText);
                }
            }
            String text = activity.getText();
            String userMessage;
            if (StringUtils.isBlank(text)) {
                userMessage = "";
            } else {
                userMessage = Jsoup.parse(text).text().trim();
            }
            Issue issue = getIssueFromActivity(activity);
            ChatRequest chatRequest = new ChatRequest(teamsEvent.getRequesterAuth(),
                    user,
                    null,
                    userMessage,
                    activity,
                    getCommand(userMessage),
                    teamsEvent.getId(),
                    issue != null ? issue.getLangCode() : SupportedLanguage.ENGLISH,
                    ChatType.BOT_MESSAGE,
                    issue,
                    submitActivity);
            boolean isValidSubmit = validateSubmitActivity(submitActivity, teamsEvent, chatRequest);
            ChatRequest filledChatRequest = fillImageData(chatRequest);
            ProcessorType type = getProcessorType(activity, filledChatRequest, issue);
            ProcessorRequest request = new ProcessorRequest(type, filledChatRequest, issue, !isValidSubmit);
            request.setSkipProcessingResult(shouldSkipProcessing(filledChatRequest, teamsEvent));
            return request;
        } catch (Exception ex) {
            LOG.error("Failed to parse activity. Received activity {}", ChatUtils.toJson(teamsEvent.getActivity()));
            throw ex;
        }
    }

    private boolean validateSubmitActivity(boolean submitActivity, TeamsEvent teamsEvent, ChatRequest chatRequest) {
        if (!submitActivity) {
            return true;
        }
        Map<String, Object> value = (Map<String, Object>) teamsEvent.getActivity().getValue();
        if (value.containsKey("wizardId")) {
            String wizardId = (String) value.get("wizardId");
            Issue requestIssue = chatRequest.getIssue();
            return requestIssue != null && wizardId.equalsIgnoreCase(requestIssue.getWizardId());
        }
        return false;
    }

    private boolean isSubmitActivity(Activity activity) {
        return StringUtils.isBlank(activity.getText()) && activity.getValue() != null && activity.getValue() instanceof Map;
    }

    private ProcessorType getProcessorType(Activity activity, ChatRequest chatRequest, Issue issue) {
        Optional<Boolean> value = service.getValue(SettingConstants.SUPPORT_MODE);
        boolean supportModeEnabled = value.isPresent() && value.get();
        ProcessorType type;
        boolean issueInChatMode = isIssueInChatMode(issue);
        if (activity.getConversation() != null && !activity.getConversation().isGroup()) {
            return ProcessorType.PRIVATE_CHAT;
        }
        if (chatRequest.getCommand() != null &&
                (chatRequest.getCommand() == CommandEnum.CLOSE_CHAT || chatRequest.getCommand() == CommandEnum.USER_CLOSE_ISSUE)) {
            return ProcessorType.COMMAND;
        }
        if ((chatRequest.getCommand() == null || chatRequest.getCommand() == CommandEnum.HELP) &&
                supportModeEnabled && issue != null && (issueInChatMode || !issue.isSmartReplyProcess())) {
            return ProcessorType.SUPPORT;
        }
        if (chatRequest.getCommand() != null) {
            type = ProcessorType.COMMAND;
        } else if (supportModeEnabled && issue != null && issue.isSmartReplyProcess()) {
            type = ProcessorType.RETRY_CREATE_ISSUE;
        } else {
            type = ProcessorType.AI;
        }
        return type;
    }

    private boolean isIssueInChatMode(Issue issue) {
        if (issue == null || issue.getStatus() == IssueStatus.DONE) {
            LOG.trace("Related issue is not found or marked as done");
            return false;
        }
        if (!issue.isChatMode()) {
            LOG.trace("Issue is not in chat mode");
            return false;
        }
        return true;
    }

    private Issue getIssueFromActivity(Activity activity) {
        String sourceChannelId = ChatUtils.extractChannelId(activity);
        Optional<Channel> supportChannel = channelDao.findById(sourceChannelId);
        boolean isSupportChannel = supportChannel.isPresent();
        String sourceThreadId = ChatUtils.extractThreadId(activity);
        Optional<Issue> relatedIssue = isSupportChannel
                ? issueDao.findBySupportThread(sourceThreadId)
                : issueDao.findByRequestThread(sourceThreadId);
        return relatedIssue.orElse(null);
    }


    private ChatRequest fillImageData(ChatRequest chatRequest) {
        LOG.info("Trying to extract image data for request");
        List<Attachment> attachments = chatRequest.getActivity().getAttachments();
        if (CollectionUtils.isEmpty(attachments)) {
            LOG.trace("Attachments for request are not found");
            return chatRequest;
        }
        LOG.trace("Found {} attachments for request {}", attachments.size(), chatRequest.getActivity().getId());
        List<ImageAttachment> images = new ArrayList<>();
        for (Attachment attachment : attachments) {
            try {
                if (!attachment.getContentType().contains("image")) {
                    LOG.trace("Attachment with type {} will be skipped", attachment.getContentType());
                    continue;
                }
                if (attachment.getContentUrl().contains("personal-expressions")) {
                    LOG.trace("Expression image will be skipped");
                    continue;
                }
                byte[] imageAttachmentData = RetryUtils.withRetry(
                        () -> botAdapter.getImageAttachmentData(attachment.getContentUrl()));
                Resource image = new InputStreamResource(new ByteArrayInputStream(
                        imageAttachmentData));
                Message userMessage = new UserMessage("Here is image",
                        List.of(new Media(MimeTypeUtils.IMAGE_PNG, image)));
                ChatResponse call = azureOpenAiChatModel.call(new Prompt(List.of(IMAGE_SYSTEM_MESSAGE, userMessage), imageOption));
                String description = call.getResult().getOutput().getText();
                images.add(new ImageAttachment(ChatUtils.extractImageNameFromTeamsAttachment(attachment), attachment.getContentType(),
                        description, imageAttachmentData));
                LOG.trace("Image successfully prepared");
            } catch (Exception ex) {
                LOG.error("Failed to download attachment {}", attachment.getContentUrl(), ex);
            }
        }

        chatRequest.setImagesAttachments(images);
        return chatRequest;
    }

    private boolean isEditMessage(TeamsEvent activity) {
        try {
            Map channelData = (Map) activity.getActivity().getChannelData();
            String eventType = (String) channelData.get("eventType");
            return "editMessage".equalsIgnoreCase(eventType);
        } catch (Exception ex) {
            LOG.error("Failed to check message type. Received activity {}", ChatUtils.toJson(activity.getActivity()));
            return false;
        }
    }

    private CommandEnum getCommand(String userMessage) {
        if (userMessage.startsWith(botName)) {
            String trim = userMessage.replace(botName, "").trim();
            return CommandEnum.getRelatedCommandNullable(trim);
        }
        return null;
    }

    private User extractUser(ChannelAccount from) {
        Optional<Boolean> supportMode = service.getValue(SettingConstants.SUPPORT_MODE);
        boolean supportModeEnable = supportMode.isPresent() && supportMode.get();
        if (supportModeEnable) {
            LOG.trace("User will be identified based on teams data");
            User user = new User();
            user.setName(from.getName());
            user.setEmail(from.getName());
            user.setAad(from.getAadObjectId());
            return user;
        }
        LOG.trace("User will be identified based on db data");
        String name = from.getName();
        String aadObjectId = from.getAadObjectId();
        Optional<User> user = userService.findByAad(aadObjectId);
        if (user.isPresent()) {
            return user.get();
        }
        user = userService.findByName(name);
        return user.orElseThrow(() -> new UnknownUserException(
                String.format("Failed to find user with id %s and name \"%s\"", aadObjectId, name)));
    }
}
