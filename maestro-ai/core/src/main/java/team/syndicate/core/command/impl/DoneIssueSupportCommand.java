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

import com.microsoft.bot.builder.MessageFactory;
import com.microsoft.bot.schema.Activity;
import com.microsoft.bot.schema.ChannelAccount;
import io.maestro3.sdk.internal.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.ICommand;
import team.syndicate.core.command.exception.DataException;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.dao.IssueDao;
import team.syndicate.core.model.AadEntry;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.ChatType;
import team.syndicate.core.model.EmailResponse;
import team.syndicate.core.model.HistoryMark;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.service.IMessageHistoryService;
import team.syndicate.core.service.ITicketServiceFactory;
import team.syndicate.core.service.notifier.IResponseNotifier;
import team.syndicate.core.service.notifier.ITeamsBotAdapter;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.core.utils.ChatResponseUtils;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.entity.db.user.User;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class DoneIssueSupportCommand implements ICommand {

    private static final Logger LOG = LoggerFactory.getLogger(DoneIssueSupportCommand.class);

    private final IssueDao issueDao;
    private final ChannelDao channelDao;
    private final IMessageHistoryService messageHistoryService;
    private final ITeamsBotAdapter<TeamsResponse> teamsBotAdapter;
    private final IResponseNotifier responseNotifier;
    private final ITicketServiceFactory ticketService;
    private final String botName;
    private final String botEmail;

    @Autowired
    public DoneIssueSupportCommand(
            IssueDao issueDao,
            ChannelDao channelDao,
            IMessageHistoryService messageHistoryService,
            ITeamsBotAdapter teamsBotAdapter, IResponseNotifier responseNotifier,
            ITicketServiceFactory ticketService,
            @Value("${reporting.inbound.support.syndi.email}") String botEmail,
            @Value("${ms.teams.bot.name}") String botName) {
        this.issueDao = issueDao;
        this.botEmail = botEmail;
        this.channelDao = channelDao;
        this.messageHistoryService = messageHistoryService;
        this.teamsBotAdapter = teamsBotAdapter;
        this.responseNotifier = responseNotifier;
        this.ticketService = ticketService;
        this.botName = botName;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        String message = dto.getMessage();
        String[] split = message.trim().split("\\s+");
        String commandAlias = CommandEnum.SUPPORT_DONE_ISSUE.getAlias();
        if (split.length != 3 || !split[1].equalsIgnoreCase(commandAlias)) {
            return TeamsResponse.botMessage("Bad request format. Usage: @Syndi done_issue <hours>. Example: @Syndi done_issue 0.5");
        }
        Double timeSpent;
        try {
            timeSpent = Double.parseDouble(split[2]);
            if (timeSpent <= 0) {
                return ChatResponseUtils.botMessage("Time spent must be a positive number.", ChatType.BOT_MESSAGE);
            }
        } catch (NumberFormatException e) {
            return ChatResponseUtils.botMessage("Invalid time format. Example: @Syndi done_issue 0.5", ChatType.BOT_MESSAGE);
        }

        try {
            String requesterEmail = dto.getRequester().getEmail();
            Activity activity = dto.getActivity();
            if (!isSupportChannel(activity)) {
                return TeamsResponse.botMessage("This command can be executed only from support channel.");
            }

            String supportThreadId = ChatUtils.extractThreadId(activity);
            Optional<Issue> byThreadId = issueDao.findBySupportThread(supportThreadId);
            if (byThreadId.isEmpty()) {
                return TeamsResponse.botMessage("Failed to find issue in the current thread.");
            }
            Issue issue = byThreadId.get();
            boolean oldModExists = issue.getModificator() != null;

            if (issue.getStatus() == IssueStatus.CHAT_OPEN) {
                return TeamsResponse.botMessage("You cannot finish an issue with an opened chat. Close the chat first, then try again.");
            }
            if (issue.getStatus() == IssueStatus.DONE) {
                return TeamsResponse.botMessage("Issue is already closed.");
            }
            updateIssue(activity, requesterEmail, issue, timeSpent);
            if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(issue.getRemoteTicketId())) {
                ticketService.async().addCommentToIssue(
                        issue.getRemoteTicketId(),
                        "System: Issue marked as DONE by " + requesterEmail
                );
                if (!oldModExists) {
                    String email = issue.getModificator()
                            .getName()
                            .replace(" ", "_")
                            .toLowerCase() + "@epam.com";
                    ticketService.async().assignIssueByEmail(issue.getRemoteTicketId(), email);
                }
                ticketService.async().transitionIssue(issue.getRemoteTicketId(), "Close", "Done");
                ticketService.async().setSpentTime(issue.getRemoteTicketId(), timeSpent, "Support activity");
            }
            sendClosedNotificationToRequester(dto, issue);
            messageHistoryService.dropHistory(issue.getId());

            return TeamsResponse.botMessage("Issue [" + issue.getId() + "] successfully marked as DONE.");

        } catch (DataException e) {
            LOG.error("Error marking issue as done: {}", e.getMessage(), e);
            return TeamsResponse.botMessage("Failed to mark the issue as DONE. Please try again later.");
        }
    }

    private void sendClosedNotificationToRequester(ChatRequest dto, Issue issue) {
        String response = "Issue closed by support team";
        if (issue.getIssueSource() == ChatType.BOT_MESSAGE) {
            teamsBotAdapter.publishToThread(
                    dto,
                    MessageFactory.text(response),
                    issue.getRequestTreadId()
            );
        } else if (issue.getIssueSource() == ChatType.EMAIL) {
            ChatRequest emailRequest = new ChatRequest(dto);
            emailRequest.setId(null); // todo implement email msg-id storage and use them here to correctly process in-reply to chain
            User receiver = new User();
            receiver.setEmail(issue.getCreator().getEmail());
            emailRequest.setRequester(receiver);
            String remainder = ChatType.EMAIL.getRemainder(botName);
            Map<String, Object> dataForTemplate = new HashMap<>();
            dataForTemplate.put("response", response);
            dataForTemplate.put("remainder", remainder);
            dataForTemplate.put("botEmail", botEmail);
            dataForTemplate.put("botName", botName);
            EmailResponse emailResponse = EmailResponse.botMessageWithTemplate(
                    response,
                    dataForTemplate,
                    AiConstants.Templates.Email.DEFAULT_TEMPLATE
            );
            responseNotifier.send(emailRequest, emailResponse);
        }
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.SUPPORT_DONE_ISSUE;
    }

    private void updateIssue(Activity activity, String supportMember, Issue issue, Double timeSpent) {
        long modificationTime = System.currentTimeMillis();

        ChannelAccount from = activity.getFrom();
        AadEntry creator = new AadEntry(
                from.getId(),
                from.getName(),
                from.getAadObjectId(),
                from.getRole() != null ? from.getRole().name() : null,
                issue.getCreator().getEmail()
        );

        issue.setModificator(creator);
        issue.setModificationTime(modificationTime);

        issue.getHistoryMarks().add(new HistoryMark(
                modificationTime,
                String.format("Marked as DONE by user %s, time spent: %.2fh", supportMember, timeSpent)
        ));
        issue.setStatus(IssueStatus.DONE);

        issueDao.save(issue);
    }

    private boolean isSupportChannel(Activity activity) {
        String targetChannelId = ChatUtils.extractChannelId(activity);
        Optional<Channel> channel = channelDao.findById(targetChannelId);
        return channel.isPresent();
    }
}
