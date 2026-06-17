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
import com.microsoft.bot.schema.Entity;
import com.microsoft.bot.schema.TextFormatTypes;
import org.apache.commons.text.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.core.dao.IssueDao;
import team.syndicate.core.model.AadEntry;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.core.model.ProcessorType;
import team.syndicate.core.processor.IPrivateChannelProcessor;
import team.syndicate.core.service.notifier.ITeamsBotAdapter;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.utils.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


@Service
public class PrivateChatProcessor implements IPrivateChannelProcessor {
    private static final Logger LOG = LoggerFactory.getLogger(PrivateChatProcessor.class);

    private static final Pattern ID_PATTERN = Pattern.compile("\\bai-[A-Za-z0-9]{10,}\\b");
    private static final Pattern SECRET_PATTERN = Pattern.compile("https://secret\\.epam\\.com/getmsg\\?token=[.\\-_A-Za-z0-9]+");
    private final IssueDao issueDao;
    private final ITeamsBotAdapter botAdapter;
    private final String botName;

    @Autowired
    public PrivateChatProcessor(IssueDao issueDao,
                                ITeamsBotAdapter botAdapter,
                                @Value("${ms.teams.bot.name}") String botName) {
        this.issueDao = issueDao;
        this.botAdapter = botAdapter;
        this.botName = botName;
    }

    @Override
    public ChatResponse process(ChatRequest request) {
        LOG.trace("Processing activity in PrivateChatProcessor");
        Activity activity = request.getActivity();
        String conversationType = activity.getConversation().getConversationType();
        if (!"personal".equals(conversationType)) {
            LOG.trace("Activity is not related to personal chat and must be processed with next processor");
            return null;
        }
        Collection<Issue> issues = issueDao.findUserIssue(activity.getFrom().getName());
        if (issues.isEmpty()) {
            LOG.trace("User do not have opened issues");
            return getChatResponse("You do not have opened issue.");
        }
        String issueId;
        if (issues.size() == 1) {
            issueId = issues.stream().findFirst().map(Issue::getId).orElse(null);
            LOG.trace("Only one opened issue({}) found for user", issueId);
        } else {
            issueId = extractId(activity.getText());
            LOG.trace("Extracted issue({}) found for user", issueId);
        }
        if (StringUtils.isBlank(issueId)) {
            String ids = issues.stream()
                    .filter(i ->i.getStatus() != IssueStatus.DONE)
                    .map(Issue::getId)
                    .collect(Collectors.joining(", ", "[", "]"));
            LOG.trace("Issue for user was not extracted");
            return getChatResponse("Can't get issue id. Please specify issue id and try again." +
                    "\nAvailable issue ids - " + ids);
        }
        Optional<Issue> issueOptional = issues.stream().filter(i -> i.getId().equals(issueId)).findFirst();
        if (issueOptional.isEmpty()) {
            LOG.trace("Issue for id {} is not found in db", issueId);
            return getChatResponse("Failed to find opened issue with id " + issueId);
        }
        Issue issue = issueOptional.get();
        if (issue.getStatus() == IssueStatus.DONE) {
            LOG.trace("Issue for id {} was closed and cant be updated", issueId);
            return getChatResponse("Issue already closed. Create new one");
        }
        List<String> links = extractLinks(activity.getText());
        if (links.isEmpty()) {
            LOG.trace("Failed to extract secret links");
            return getChatResponse("Can't resolve secret. Please paste a link to the secret from the secret portal.");
        }
        String targetChannelId = issue.getSupportTreadId();
        AadEntry supportIssueMember = issue.getModificator();
        try {
            Activity sourceActivityCopy = ChatUtils.ACTIVITY_MAPPER.readValue(ChatUtils.ACTIVITY_MAPPER.writeValueAsString(activity), Activity.class);
            sourceActivityCopy.setChannelData(null);
            sourceActivityCopy.setAttachments(null);
            sourceActivityCopy.setTextFormat(TextFormatTypes.MARKDOWN);
            String text = links.stream()
                    .map(link -> "[Link](" + link + ")")
                    .collect(Collectors.joining("<br>"));
            text = text + "<br><b>" + AiConstants.TEAMS_REMINDER_TEMPLATE.formatted(botName, botName, botName) + "</b>";
            addMention(sourceActivityCopy, supportIssueMember, text);
            LOG.trace("Sending request to support thread {}", targetChannelId);
            botAdapter.publishToThread(request, sourceActivityCopy, targetChannelId);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return getChatResponse("Secret links were sent to support teams");
    }

    @Override
    public ProcessorType getType() {
        return ProcessorType.PRIVATE_CHAT;
    }

    private void addMention(Activity sourceActivityCopy, AadEntry mentionUser, String text) {
        String mentionTxt = "";
        if (mentionUser != null) {
            Entity mention = new Entity();
            mention.setType("mention");
            sourceActivityCopy.setEntities(new ArrayList<>(Collections.singletonList(mention)));
            mention.setProperties("text", new TextNode("<at>" + mentionUser.getName() + "</at>"));
            mention.setProperties("mentioned", buildNode(mentionUser));
            mentionTxt = "<at>" + mentionUser.getName() + "</at><br>";
            LOG.trace("Added mention node to request");
        }
        sourceActivityCopy.setText(mentionTxt + "Received secret links from user<br>" + text);
    }

    private JsonNode buildNode(AadEntry mentionUser) {
        ObjectNode node = ChatUtils.ACTIVITY_MAPPER.createObjectNode();
        node.put("id", mentionUser.getId());
        node.put("name", mentionUser.getName());
        return node;
    }

    private static ChatResponse getChatResponse(String text) {
        String response = StringEscapeUtils.escapeJava(text);
        Map<String, Object> dataForTemplate = Map.of("response", response, "remainder", AiConstants.HELP_PRIVATE);
        return TeamsResponse.botMessageWithTemplate(response, dataForTemplate, AiConstants.Templates.Teams.AI_BOT_RESPONSE);
    }

    private List<String> extractLinks(String text) {
        Matcher matcher = SECRET_PATTERN.matcher(text);
        List<String> links = new ArrayList<>();
        while (matcher.find()) {
            links.add(matcher.group());
        }
        return links;
    }

    private String extractId(String text) {
        Matcher matcher = ID_PATTERN.matcher(text);
        if (matcher.find()) {
            return matcher.group();
        }
        return null;
    }
}
