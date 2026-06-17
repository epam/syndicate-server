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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.exception.UnknownUserException;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.dao.IssueDao;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatType;
import team.syndicate.core.model.EmailEvent;
import team.syndicate.core.model.ImageAttachment;
import team.syndicate.core.model.IncomingEvent;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.core.model.ProcessorRequest;
import team.syndicate.core.model.ProcessorType;
import team.syndicate.core.model.SkipProcessingResult;
import team.syndicate.core.model.SupportedLanguage;
import team.syndicate.core.service.IEventRequestMapper;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.entity.db.user.User;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.management.service.IUserService;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.JsonUtils;
import team.syndicate.utils.StringUtils;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class EmailEventRequestMapper implements IEventRequestMapper {
    private static final Logger LOG = LoggerFactory.getLogger(EmailEventRequestMapper.class);
    private static final SystemMessage IMAGE_SYSTEM_MESSAGE = new SystemMessage("Provide full detailed description of the provided image. You description will be used for rag context data");
    private final AzureOpenAiChatOptions imageOption;
    private final AzureOpenAiChatModel azureOpenAiChatModel;
    private final IUserService userService;
    private final String botName;
    private final String botEmail;
    private final ISettingService service;
    private final IssueDao issueDao;

    public EmailEventRequestMapper(IUserService userService, @Value("${ms.teams.bot.name}") String botName,
                                   @Value("${reporting.inbound.support.syndi.email}") String botEmail,
                                   @Value("${spring.ai.azure.openai.chat.options.image-deployment}") String deploymentImageRecognition,
                                   ISettingService service,
                                   AzureOpenAiChatModel azureOpenAiChatModel, IssueDao issueDao) {
        this.imageOption = AzureOpenAiChatOptions.builder()
                .deploymentName(deploymentImageRecognition)
                .build();
        this.userService = userService;
        this.botName = botName;
        this.botEmail = botEmail;
        this.service = service;
        this.azureOpenAiChatModel = azureOpenAiChatModel;
        this.issueDao = issueDao;
    }

    @Override
    public boolean supports(IncomingEvent event) {
        return event instanceof EmailEvent;
    }

    @Override
    public ProcessorRequest getRequest(IncomingEvent event) {
        if (!(event instanceof EmailEvent emailEvent)) {
            throw new IllegalArgumentException("Incoming event is not an instance of EmailEvent");
        }
        LOG.info("Processing EmailEvent");
        return prepareRequest(emailEvent);
    }

    private ProcessorRequest prepareRequest(EmailEvent emailEvent) {
        try {
            User user = extractUser(emailEvent);
            String text = emailEvent.getBody();
            String userMessage;
            if (StringUtils.isBlank(text)) {
                userMessage = "";
            } else {
                userMessage = Jsoup.parse(text).text().trim();
            }
            Optional<Issue> issueOptional = resolveRelatedIssue(emailEvent);
            Issue issue = issueOptional.orElse(null);
            ChatRequest chatRequest = new ChatRequest(null,
                    user,
                    emailEvent.getSubject(),
                    userMessage,
                    null,
                    getCommand(userMessage),
                    emailEvent.getId(),
                    issue != null ? issue.getLangCode() : SupportedLanguage.ENGLISH,
                    ChatType.EMAIL,
                    issue,
                    false);
            chatRequest.setRawMessage(text);
            ChatRequest filledChatRequest = fillImageData(chatRequest, emailEvent);
            ProcessorType type = getProcessorType(filledChatRequest, issue);
            ProcessorRequest request = new ProcessorRequest(type, filledChatRequest, issue);
            request.setSkipProcessingResult(shouldSkipProcessing(filledChatRequest, emailEvent));
            return request;
        } catch (Exception ex) {
            LOG.error("Failed to parse email. Received email {}", JsonUtils.convertToJson(emailEvent));
            throw ex;
        }
    }

    private SkipProcessingResult shouldSkipProcessing(ChatRequest chatRequest, EmailEvent teamsEvent) {
        if (Objects.requireNonNull(teamsEvent.getType()) == ChatType.EMAIL) {
            if (StringUtils.isBlank(chatRequest.getMessage())) {
                return new SkipProcessingResult(true, "Get message without text, skipping");
            }
            return new SkipProcessingResult(false, null);
        }
        return new SkipProcessingResult(true, "Unsupported activity type: " + teamsEvent.getType());
    }

    public Optional<Issue> resolveRelatedIssue(EmailEvent emailEvent) {
        List<String> possibleIds = collectPossibleIssueIds(emailEvent);
        Map<String, Integer> idCounts = countIdOccurrences(possibleIds);
        return selectMostLikelyIdAndFindIssue(idCounts, emailEvent.getId());
    }

    private List<String> collectPossibleIssueIds(EmailEvent emailEvent) {
        List<String> possibleIds = new ArrayList<>();
        possibleIds.addAll(collectIdsFromCustomHeader(emailEvent));
        possibleIds.addAll(collectIdsFromHeaders(emailEvent));
        possibleIds.addAll(collectIdsFromSubject(emailEvent));
        possibleIds.addAll(collectIdsFromReceivers(emailEvent));
        return possibleIds;
    }

    private List<String> collectIdsFromCustomHeader(EmailEvent emailEvent) {
        List<String> ids = new ArrayList<>();
        Map<String, String> metadata = emailEvent.getMetadata();
        String customHeader = metadata != null ? metadata.get(AiConstants.Email.CUSTOM_HEADER) : null;
        if (customHeader != null && !customHeader.isBlank()) {
            ids.add(customHeader.trim());
        }
        return ids;
    }

    /**
     * Collects all unique IDs from email headers, uses issueDao.findByRelatedMessages to find related issues,
     * collects their IDs, and returns them as a list.
     *
     * @param emailEvent the email event
     * @return list of related issue IDs
     */
    private List<String> collectIdsFromHeaders(EmailEvent emailEvent) {
        Set<String> headerIds = new java.util.HashSet<>();
        Map<String, String> metadata = emailEvent.getMetadata();
        String messageId = emailEvent.getMessageId();
        if (StringUtils.isNotBlank(messageId)) {
            headerIds.add(messageId.trim());
        }
        if (metadata != null) {
            String messageIdHeader = metadata.get("Message-ID");
            if (StringUtils.isNotBlank(messageIdHeader)) {
                headerIds.add(messageIdHeader.trim());
            }
        }
        String inReplyTo = emailEvent.getReplyToId();
        if (StringUtils.isNotBlank(inReplyTo)) {
            headerIds.add(inReplyTo.trim());
        }
        if (metadata != null) {
            String inReplyToHeader = metadata.get("In-Reply-To");
            if (StringUtils.isNotBlank(inReplyToHeader)) {
                headerIds.add(inReplyToHeader.trim());
            }
            String references = metadata.get("References");
            if (StringUtils.isNotBlank(references)) {
                for (String ref : references.split(" ")) {
                    if (StringUtils.isNotBlank(ref)) {
                        headerIds.add(ref.trim());
                    }
                }
            }
        }
        Collection<Issue> relatedIssues = issueDao.findByRelatedMessages(headerIds);
        Set<String> relatedIssueIds = new HashSet<>();
        for (Issue issue : relatedIssues) {
            if (issue != null && StringUtils.isNotBlank(issue.getId())) {
                relatedIssueIds.add(issue.getId());
            }
        }
        return new ArrayList<>(relatedIssueIds);
    }

    private List<String> collectIdsFromSubject(EmailEvent emailEvent) {
        List<String> ids = new ArrayList<>();
        String subject = emailEvent.getSubject();
        if (StringUtils.isNotBlank(subject)) {
            String idFromSubject = extractIdFromReplySubject(subject);
            if (idFromSubject != null && !idFromSubject.isBlank()) {
                ids.add(idFromSubject.trim());
            }
        }
        return ids;
    }

    private List<String> collectIdsFromReceivers(EmailEvent emailEvent) {
        List<String> ids = new ArrayList<>();
        Map<String, Set<String>> receivers = emailEvent.getReceivers();
        if (receivers != null) {
            String normalizedBotEmail = ChatUtils.normalizeEmail(botEmail);
            for (Set<String> addresses : receivers.values()) {
                if (!CollectionUtils.isEmpty(addresses)) {
                    for (String address : addresses) {
                        if (ChatUtils.normalizeEmail(address).equalsIgnoreCase(normalizedBotEmail)) {
                            String idFromBotSubaddress = extractIdFromSubaddress(address);
                            if (idFromBotSubaddress != null && !idFromBotSubaddress.isBlank()) {
                                ids.add(idFromBotSubaddress.trim());
                            }
                        }
                    }
                }
            }
        }
        return ids;
    }

    private Map<String, Integer> countIdOccurrences(List<String> possibleIds) {
        Map<String, Integer> idCounts = new java.util.HashMap<>();
        for (String id : possibleIds) {
            idCounts.put(id, idCounts.getOrDefault(id, 0) + 1);
        }
        return idCounts;
    }

    private Optional<Issue> selectMostLikelyIdAndFindIssue(Map<String, Integer> idCounts, String emailEventId) {
        String selectedId = idCounts.entrySet().stream()
                .filter(e -> e.getValue() > 1)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
        if (selectedId == null) {
            LOG.warn("No matching issue id found in at least two sources for email: {}", emailEventId);
            return Optional.empty();
        }
        return issueDao.findById(selectedId);
    }

    private String extractIdFromReplySubject(String subject) {
        if (StringUtils.isBlank(subject)) return null;
        // Look for pattern: [IssueId: ai-234234234]
        Pattern pattern = Pattern.compile("\\[IssueId: (ai-[a-zA-Z0-9]+)]");
        Matcher matcher = pattern.matcher(subject);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private String extractIdFromSubaddress(String email) {
        if (email == null) return null;
        int plusIdx = email.indexOf('+');
        int atIdx = email.indexOf('@');
        if (plusIdx > 0 && atIdx > plusIdx) {
            return email.substring(plusIdx + 1, atIdx);
        }
        return null;
    }

    private ProcessorType getProcessorType(ChatRequest chatRequest, Issue issue) {
        Optional<Boolean> value = service.getValue(SettingConstants.SUPPORT_MODE);
        boolean supportModeEnabled = value.isPresent() && value.get();
        ProcessorType type;
        if (chatRequest.getCommand() == null &&
                supportModeEnabled && issue != null && (!isIssueInChatMode(issue) || issue.isSmartReplyProcess())) {
            type = ProcessorType.RETRY_CREATE_ISSUE;
        } else if (supportModeEnabled && isIssueInChatMode(issue)) {
            type = ProcessorType.SUPPORT;
        } else {
            type = ProcessorType.AI;
        }
        return type;
    }

    private boolean isIssueInChatMode(Issue relatedIssue) {
        if (relatedIssue == null || relatedIssue.getStatus() == IssueStatus.DONE) {
            LOG.trace("Related issue is not found or marked as done");
            return false;
        }
        return relatedIssue.isChatMode();
    }

    private ChatRequest fillImageData(ChatRequest request, EmailEvent emailEvent) {
        LOG.info("Trying to extract image data for request");
        List<ImageAttachment> attachments = emailEvent.getImages();
        if (CollectionUtils.isEmpty(attachments)) {
            LOG.trace("Attachments for request are not found");
            return request;
        }
        LOG.trace("Found {} attachments for request {}", attachments.size(), emailEvent.getId());
        List<ImageAttachment> images = new ArrayList<>();
        for (ImageAttachment attachment : attachments) {
            try {
                if (!attachment.getContentType().toLowerCase().contains("image")) {
                    LOG.trace("Attachment with type {} will be skipped", attachment.getContentType());
                    continue;
                }
                Resource image = new InputStreamResource(new ByteArrayInputStream(
                        attachment.getContent()));
                Message userMessage = new UserMessage("Here is image",
                        List.of(new Media(MimeTypeUtils.IMAGE_PNG, image)));
                ChatResponse call = azureOpenAiChatModel.call(new Prompt(List.of(IMAGE_SYSTEM_MESSAGE, userMessage), imageOption));
                String description = call.getResult().getOutput().getText();
                attachment.setDescription(description);
                images.add(attachment);
                LOG.trace("Image successfully prepared");
            } catch (Exception ex) {
                LOG.error("Failed to process attachments", ex);
            }
        }

        request.setImagesAttachments(images);
        return request;
    }

    private CommandEnum getCommand(String userMessage) {
        if (userMessage.startsWith(botName)) {
            String trim = userMessage.replace(botName, "").trim();
            return CommandEnum.getRelatedCommandNullable(trim);
        }
        return null;
    }

    private User extractUser(EmailEvent emailEvent) {
        Optional<Boolean> supportMode = service.getValue(SettingConstants.SUPPORT_MODE);
        boolean supportModeEnable = supportMode.isPresent() && supportMode.get();
        String name = emailEvent.getSenderName() == null
                ? emailToName(emailEvent.getSenderEmail())
                : emailEvent.getSenderName();
        if (supportModeEnable) {
            LOG.trace("User will be identified based on email data");
            User user = new User();
            user.setName(name);
            user.setEmail(emailEvent.getSenderEmail());
            return user;
        }
        LOG.trace("User will be identified based on db data");
        Optional<User> user = userService.findByName(name);
        if (user.isPresent()) {
            return user.get();
        }
        user = userService.findByEmail(emailEvent.getSenderEmail());
        return user.orElseThrow(() -> new UnknownUserException(
                String.format("Failed to find user with name %s and email %s", name, emailEvent.getSenderEmail())));
    }

    private String emailToName(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        String localPart = email.substring(0, email.indexOf('@'));
        String[] parts = localPart.split("[_.-]");
        StringBuilder nameBuilder = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                if (!nameBuilder.isEmpty()) {
                    nameBuilder.append(' ');
                }
                nameBuilder.append(Character.toUpperCase(part.charAt(0)));
                if (part.length() > 1) {
                    nameBuilder.append(part.substring(1));
                }
            }
        }
        return nameBuilder.toString();
    }
}
