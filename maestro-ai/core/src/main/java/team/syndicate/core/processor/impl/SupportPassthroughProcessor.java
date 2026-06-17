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
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.microsoft.bot.schema.Activity;
import com.microsoft.bot.schema.Attachment;
import com.microsoft.bot.schema.Entity;
import com.microsoft.bot.schema.Mention;
import com.microsoft.bot.schema.TextFormatTypes;
import com.microsoft.bot.schema.teams.TeamsChannelAccount;
import io.maestro3.sdk.internal.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.dao.IssueDao;
import team.syndicate.core.model.AadEntry;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.ChatType;
import team.syndicate.core.model.EmailResponse;
import team.syndicate.core.model.HistoryMark;
import team.syndicate.core.model.ImageAttachment;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.core.model.ProcessorType;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.processor.ISupportPassthroughProcessor;
import team.syndicate.core.service.ITicketServiceFactory;
import team.syndicate.core.service.notifier.IResponseNotifier;
import team.syndicate.core.service.notifier.ITeamsBotAdapter;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.core.utils.HtmlImageSubstitutor;
import team.syndicate.entity.db.user.User;
import team.syndicate.utils.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */
@Service
public class SupportPassthroughProcessor implements ISupportPassthroughProcessor {
    private static final Logger LOG = LoggerFactory.getLogger(SupportPassthroughProcessor.class);
    private final IssueDao issueDao;
    private final ChannelDao channelDao;
    private final ITeamsBotAdapter<TeamsResponse> botAdapter;
    private final String botName;
    private final String botEmail;
    private final ITicketServiceFactory ticketService;
    private final IResponseNotifier responseNotifier;
    private final String botTenantId;

    @Autowired
    public SupportPassthroughProcessor(IssueDao issueDao, ChannelDao channelDao,
                                       ITeamsBotAdapter<TeamsResponse> botAdapter,
                                       @Value("${ms.teams.bot.name}") String botName,
                                       @Value("${reporting.inbound.support.syndi.email}") String botEmail,
                                       @Value("${ms.teams.bot.tenant}") String botTenantId,
                                       ITicketServiceFactory ticketService,
                                       IResponseNotifier responseNotifier) {
        this.issueDao = issueDao;
        this.channelDao = channelDao;
        this.responseNotifier = responseNotifier;
        this.botEmail = botEmail;
        this.botTenantId = botTenantId;
        this.botAdapter = botAdapter;
        this.botName = botName;
        this.ticketService = ticketService;
    }

    @Override
    public ChatResponse process(ChatRequest request) {
        LOG.info("Processing support passthrough request");
        Issue issue = request.getIssue();
        if (issue == null || issue.getStatus() == IssueStatus.DONE) {
            LOG.trace("Related issue is not found or marked as done");
            return null;
        }
        boolean isSupportChannel = isEventFromSupportChannel(request);
        if (isSupportChannel && !issue.isChatMode()) {
            LOG.trace("Issue is not in chat mode");
            return null;
        }


        if (issue.getIssueSource() == ChatType.BOT_MESSAGE) {
            processTeamsFlow(request, isSupportChannel);
        } else {
            if (isSupportChannel) {
                sendSupportMsgToEmail(request);
            } else {
                sendEmailMsgToSupport(request);
            }
        }
        return TeamsResponse.empty();
    }

    private void sendEmailMsgToSupport(ChatRequest request) {
        Issue issue = request.getIssue();
        if (issue == null || issue.getSupportTreadId() == null) {
            LOG.warn("Issue or support thread id is null, cannot forward email to support. requestId={}", request.getId());
            return;
        }
        if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(issue.getRemoteTicketId())) {
            ticketService.async().addCommentToIssue(issue.getRemoteTicketId(),
                    request.getRequester().getName() + ": " + request.getMessage());
        }

        String html = Optional.ofNullable(request.getRawMessage())
                .filter(s -> !s.isBlank())
                .orElse(Optional.ofNullable(request.getMessage()).orElse(""));

        Activity activity = Activity.createMessageActivity();
        activity.setTextFormat(TextFormatTypes.XML);
        activity.setText(html);
        activity = ChatUtils.attachMention(activity, issue.getModificator());

        String supportThreadId = issue.getSupportTreadId();
        LOG.trace("Forwarding email body to Teams thread {}", supportThreadId);
        String serviceUrl = AiConstants.DEFAULT_TEAMS_SERVICE_URL_PATTERN.formatted(botTenantId);
        botAdapter.publishToThread(serviceUrl, activity, supportThreadId);

        List<ImageAttachment> imgs = request.getImagesAttachments();
        if (imgs != null && !imgs.isEmpty()) {
            List<byte[]> contentList = new ArrayList<>(imgs.size());
            for (ImageAttachment p : imgs) {
                if (p != null && p.getContent() != null && p.getContent().length > 0) {
                    contentList.add(p.getContent());
                }
            }
            if (!contentList.isEmpty()) {
                LOG.trace("Publishing {} image attachment(s) to Teams thread {}", contentList.size(), supportThreadId);
                botAdapter.publishImageAttachmentToThread(
                        request.getId(),                  // activityId for log
                        contentList,
                        serviceUrl,
                        supportThreadId
                );
            }
        }

        String fromUser = request.getRequester() != null ? request.getRequester().getName() : "email";
        updateIssue(issue, fromUser);

    }

    private void sendSupportMsgToEmail(ChatRequest request) {
        Issue issue = request.getIssue();
        Activity activity = request.getActivity();
        if (activity == null) {
            LOG.warn("Activity is null in support→email flow. requestId={}", request.getId());
            return;
        }
        if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(issue.getRemoteTicketId())) {
            ticketService.async().addCommentToIssue(issue.getRemoteTicketId(),
                    request.getRequester().getName() + ": " + request.getActivity().getText());
        }

        String responseHtml = Optional.ofNullable(resolveFormattedText(activity))
                .filter(s -> !s.isBlank())
                .orElse(Optional.ofNullable(activity.getText()).orElse(""))
                .replace(botName, "");
        responseHtml = HtmlImageSubstitutor.substituteImages(responseHtml, request.getImagesAttachments());
        if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(issue.getRemoteTicketId())) {
            ticketService.async().addCommentToIssue(issue.getRemoteTicketId(),
                    request.getRequester().getName() + ": " + responseHtml);
        }

        String remainder = ChatType.EMAIL.getRemainder(botName);
        Map<String, Object> dataForTemplate = new HashMap<>();
        dataForTemplate.put("response", responseHtml);
        dataForTemplate.put("remainder", remainder);
        dataForTemplate.put("botName", botName);
        dataForTemplate.put("botEmail", botEmail);
        String templateName = ChatType.EMAIL.getHolder().defaultTemplate();

        Map<String, byte[]> emailAttachments = new LinkedHashMap<>();
        List<ImageAttachment> imgs = request.getImagesAttachments();
        if (imgs != null && !imgs.isEmpty()) {
            int idx = 1;
            for (ImageAttachment p : imgs) {
                if (p != null && p.getContent() != null && p.getContent().length > 0) {
                    emailAttachments.put("image" + idx, p.getContent());
                    idx++;
                }
            }
        }

        EmailResponse emailResponse = EmailResponse.botMessageWithTemplate(
                responseHtml,
                dataForTemplate,
                templateName,
                emailAttachments
        );

        ChatRequest emailRequest = new ChatRequest(request);
        emailRequest.setId(null); // todo implement email msg-id storage and use them here to correctly process in-reply to chain
        User receiver = new User();
        receiver.setEmail(issue.getCreator().getEmail());
        emailRequest.setRequester(receiver);

        responseNotifier.send(emailRequest, emailResponse);

        String fromUser = activity.getFrom() != null ? activity.getFrom().getName() : "support";
        updateIssue(issue, fromUser);
    }

    private void processTeamsFlow(ChatRequest request, boolean isSupportChannel) {
        Issue issue = request.getIssue();
        Activity activity = request.getActivity();
        String targetChannelId = isSupportChannel
                ? issue.getRequestTreadId()
                : issue.getSupportTreadId();

        AadEntry mentionUser = isSupportChannel
                ? issue.getCreator()
                : issue.getModificator();
        if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(issue.getRemoteTicketId())) {
            ticketService.async().addCommentToIssue(issue.getRemoteTicketId(),
                    request.getRequester().getName() + ": " + activity.getText());
        }
        sendToTeams(request, issue, activity, targetChannelId, mentionUser);
    }

    private void sendToTeams(ChatRequest request, Issue issue, Activity activity, String targetChannelId, AadEntry mentionUser) {
        LOG.trace("Message will be redirected to thread {}", targetChannelId);
        try {
            Activity sourceActivityCopy = ChatUtils.ACTIVITY_MAPPER.readValue(ChatUtils.ACTIVITY_MAPPER.writeValueAsString(activity), Activity.class);
            sourceActivityCopy.setChannelData(null);
            sourceActivityCopy.setAttachments(null);
            sourceActivityCopy.setTextFormat(TextFormatTypes.XML);
            String text = resolveFormattedText(activity);
            if (mentionUser == null) {
                sourceActivityCopy.getEntities().removeIf(
                        entity -> entity.getType().equals("mention")
                );
                sourceActivityCopy.setText(text.replace("<span itemtype=\"http://schema.skype.com/Mention\" itemscope=\"\" itemid=\"0\">" + botName + "</span>", ""));
            } else {
                changeMention(sourceActivityCopy, mentionUser, text);
            }
            LOG.trace("Sending message to thread");
            botAdapter.publishToThread(request, sourceActivityCopy, targetChannelId);
            updateIssue(issue, activity.getFrom().getName());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private boolean isEventFromSupportChannel(ChatRequest request) {
        if (request.getChatType() == ChatType.EMAIL) {
            return false;
        }
        Activity activity = request.getActivity();
        String sourceChannelId = ChatUtils.extractChannelId(activity);
        Optional<Channel> supportChannel = channelDao.findById(sourceChannelId);
        return supportChannel.isPresent();
    }

    @Override
    public ProcessorType getType() {
        return ProcessorType.SUPPORT;
    }

    private void updateIssue(Issue issue, String user) {
        long modificationTime = System.currentTimeMillis();
        issue.setModificationTime(modificationTime);
        issue.getHistoryMarks().add(new HistoryMark(modificationTime,
                String.format("Message received from %s", user)));
        issueDao.save(issue);
    }

    private void changeMention(Activity sourceActivityCopy, AadEntry mentionUser, String text) {
        for (Entity entity : sourceActivityCopy.getEntities()) {
            if (entity.getType().equals("mention")) {
                Map<String, JsonNode> properties = entity.getProperties();
                JsonNode textNode = properties.get("text");
                if (textNode.asText().equals("<at>" + botName + "</at>")) {
                    properties.put("text", new TextNode("<at>" + mentionUser.getName() + "</at>"));
                    properties.put("mentioned", buildNode(mentionUser));
                }
            }
        }
        sourceActivityCopy.setText(text.replace("<span itemtype=\"http://schema.skype.com/Mention\" itemscope=\"\" itemid=\"0\">" + botName + "</span>", "<at>" + mentionUser.getName() + "</at>"));
    }

    private JsonNode buildNode(AadEntry mentionUser) {
        ObjectNode node = ChatUtils.ACTIVITY_MAPPER.createObjectNode();
        node.put("id", mentionUser.getId());
        node.put("name", mentionUser.getName());
        return node;
    }

    private String resolveFormattedText(Activity activity) {
        List<Attachment> attachments = activity.getAttachments();
        for (Attachment attachment : attachments) {
            if ("text/html".equals(attachment.getContentType())) {
                try {
                    Object content = attachment.getContent();
                    if (content instanceof String html && !html.isBlank()) {
                        return html;
                    }
                } catch (Exception e) {
                    LOG.error("Failed to convert HTML content to Markdown", e);
                }
            }
        }
        return "";
    }
}
