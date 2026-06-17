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

package team.syndicate.core.command.impl;

import com.microsoft.bot.schema.Activity;
import com.microsoft.bot.schema.ChannelAccount;
import io.maestro3.sdk.internal.util.JsonUtils;
import io.maestro3.sdk.internal.util.StringUtils;
import org.apache.commons.text.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.ICommand;
import team.syndicate.core.command.exception.DataException;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.dao.IssueDao;
import team.syndicate.core.dao.SupportScheduleDao;
import team.syndicate.core.model.AadEntry;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.HistoryMark;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.service.ILocalTeamsTemplateRenderingEngine;
import team.syndicate.core.service.ITicketServiceFactory;
import team.syndicate.core.service.notifier.IResponseNotifier;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.integration.component.msteams.MsTeamsUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RedirectIssueCommand implements ICommand {

    private static final Logger LOG = LoggerFactory.getLogger(RedirectIssueCommand.class);
    private final IssueDao issueDao;
    private final ChannelDao channelDao;
    private final ILocalTeamsTemplateRenderingEngine templateEngine;
    private final IResponseNotifier responseNotifier;
    private final ITicketServiceFactory ticketService;
    private final SupportScheduleDao supportScheduleDao;

    @Autowired
    public RedirectIssueCommand(
            IssueDao issueDao,
            IResponseNotifier responseNotifier,
            ChannelDao channelDao,
            ILocalTeamsTemplateRenderingEngine templateEngine,
            ITicketServiceFactory ticketService,
            SupportScheduleDao supportScheduleDao) {
        this.issueDao = issueDao;
        this.responseNotifier = responseNotifier;
        this.channelDao = channelDao;
        this.templateEngine = templateEngine;
        this.ticketService = ticketService;
        this.supportScheduleDao = supportScheduleDao;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        String message = dto.getMessage();
        String[] split = message.split(CommandEnum.REDIRECT_ISSUE.getAlias());
        if (split.length < 2) {
            return TeamsResponse.botMessage("Bad request format. Usage: " + CommandEnum.REDIRECT_ISSUE.getExample());
        }
        String parameterText = split[1].trim();
        if (StringUtils.isBlank(parameterText)) {
            return TeamsResponse.botMessage("Bad request format. Usage: " + CommandEnum.REDIRECT_ISSUE.getExample());
        }

        String[] params = parameterText.split("\\s+", 2);
        if (params.length < 2) {
            return TeamsResponse.botMessage("Bad request format. Provide both issueId and channelName.");
        }

        String issueId = params[0].trim();
        String channelName = params[1].trim();
        try {
            String requesterEmail = dto.getRequester().getEmail();
            Activity activity = dto.getActivity();
            if (!isSupportChannel(activity)) {
                return TeamsResponse.botMessage("Issue management available in support channels");
            }

            Optional<Issue> issueOpt = issueDao.findById(issueId);
            if (issueOpt.isEmpty()) {
                return TeamsResponse.botMessage("Failed to find issue with ID: " + issueId);
            }
            Issue issue = issueOpt.get();

            // 4. Check that the destination channel exists
            Optional<Channel> channelByName = channelDao.findChannelByName(channelName);
            if (channelByName.isEmpty()) {
                return TeamsResponse.botMessage("Failed to find channel: " + channelName);
            }
            Channel channel = channelByName.get();
            String currentChannelId = ChatUtils.extractChannelId(activity);
            if (channel.getTargetChannelId().equals(currentChannelId)) {
                return TeamsResponse.botMessage("Issue is not redirected. Already in channel: " + channelName);
            }

            if (issue.getStatus() != IssueStatus.WAITING) {
                return TeamsResponse.botMessage("You can only redirect an issue when it is in WAITING state.");
            }
            updateIssue(activity, requesterEmail, channelName, issue);

            if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(issue.getRemoteTicketId())) {
                ticketService.async().addCommentToIssue(
                        issue.getRemoteTicketId(),
                        "System: Issue successfully redirected to " + channelName + " by " + requesterEmail
                );
            }

            // 9. Build and send the final response message
            Set<AadEntry> supportUsers = supportScheduleDao.getCurrentSupport(channelName);
            Collection<Channel> channels = channelDao.listChannels();

            //Render a template containing info about the new channel & mention support
            String template = getTemplate(issue, channels, supportUsers);
            Map<String, Object> paramsMap = prepareParams(issue, supportUsers);
            String renderedTemplate = templateEngine.renderTemplate(template, paramsMap);

            //Provide a new ChatResponse that references the new channel
            String messageLink = channel.getMessageLink();
            ChatResponse chatResponse = TeamsResponse.withCallback(
                    renderedTemplate,
                    paramsMap,
                    messageLink,
                    renderedTemplate,
                    channel.getTargetChannelId(),
                    turnContext -> {
                        // Update the thread ID in the database
                        String newConversationId = turnContext.getId();
                        issueDao.updateSupportTreadId(issue.getId(), newConversationId);
                    }
            );

            //Notify the new channel
            responseNotifier.send(dto, chatResponse);

            // Return success back to the user in the original channel
            return TeamsResponse.botMessage("Issue successfully redirected to " + channelName);

        } catch (DataException e) {
            LOG.error("Error redirecting issue: {}", e.getMessage(), e);
            return TeamsResponse.botMessage("Failed to redirect issue. Please try again later.");
        }
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.REDIRECT_ISSUE;
    }

    private boolean isSupportChannel(Activity activity) {
        String targetChannelId = ChatUtils.extractChannelId(activity);
        Optional<Channel> channel = channelDao.findById(targetChannelId);
        return channel.isPresent();
    }

    private void updateIssue(Activity activity, String supportMember, String channelName, Issue issue) {
        long modificationTime = System.currentTimeMillis();
        ChannelAccount from = activity.getFrom();
        AadEntry creator = new AadEntry(
                from.getId(),
                from.getName(),
                from.getAadObjectId(),
                from.getRole() != null ? from.getRole().name() : null,
                null
        );
        issue.setModificator(creator);
        issue.setChannelName(channelName);
        issue.setModificationTime(modificationTime);

        issue.getHistoryMarks().add(
                new HistoryMark(modificationTime, String.format("Redirected to channel %s by user %s", channelName, supportMember))
        );
        issueDao.save(issue);
    }

    private String getTemplate(Issue newIssue, Collection<Channel> channels, Set<AadEntry> support) {
        String template = templateEngine.loadTemplate(AiConstants.Templates.Teams.MS_TEAMS_CREATE_ISSUE);

        // Example of data injection into the template
        Map<String, String> params = new LinkedHashMap<>();
        params.put("Creator", newIssue.getCreator().getName());
        params.put("Issue ID", newIssue.getId());
        params.put("Created at", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX")
                .format(new Date(newIssue.getCreationTime())));
        params.put("Available channels", channels.stream()
                .map(Channel::getName)
                .collect(Collectors.joining(", ")));
        params.put("Next command", "Redirect to another channel, assign to user or start progress");

        // Convert the data to a table structure
        List<MsTeamsUtils.TableRow> rows = new ArrayList<>();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            MsTeamsUtils.TableRow row = new MsTeamsUtils.TableRow();

            MsTeamsUtils.TableCell firstCell = new MsTeamsUtils.TableCell();
            MsTeamsUtils.TableCell secondCell = new MsTeamsUtils.TableCell();
            firstCell.getItems().add(new MsTeamsUtils.TableItem(entry.getKey(), true));
            secondCell.getItems().add(new MsTeamsUtils.TableItem(entry.getValue(), false));

            row.getCells().add(firstCell);
            row.getCells().add(secondCell);
            rows.add(row);
        }

        template = template.replace("$TABLE", JsonUtils.convertObjectToJson(rows));
        template = template.replace("$MENTIONS", getSupportMentions(support));

        return template;
    }

    private Map<String, Object> prepareParams(Issue newIssue, Set<AadEntry> support) {
        Map<String, Object> params = new HashMap<>();
        String mentions = support.isEmpty()
                ? "No one is on duty"
                : support.stream()
                .map(e -> "<at>" + e.getName() + "</at>")
                .collect(Collectors.joining(", "));

        params.put("title", "Redirected issue from user " + newIssue.getCreator().getName());
        params.put("description", StringEscapeUtils.escapeJava(newIssue.getExtendedDescription()));
        params.put("messageUrl", StringUtils.isNotBlank(newIssue.getOriginMessageLink()) ? newIssue.getOriginMessageLink() : "");
        params.put("ticketUrl", StringUtils.isNotBlank(newIssue.getRemoteTicketUrl()) ? newIssue.getRemoteTicketUrl() : "");
        params.put("mentions", mentions);
        return params;
    }

    private CharSequence getSupportMentions(Set<AadEntry> support) {
        List<Map<String, Object>> mentions = new ArrayList<>();
        for (AadEntry aadEntry : support) {
            Map<String, Object> mentionObj = new HashMap<>();
            mentionObj.put("type", "mention");
            mentionObj.put("text", "<at>" + aadEntry.getName() + "</at>");
            mentionObj.put("mentioned", Map.of(
                    "id", aadEntry.getId(),
                    "name", aadEntry.getName()
            ));
            mentions.add(mentionObj);
        }
        return JsonUtils.convertObjectToJson(mentions);
    }
}
