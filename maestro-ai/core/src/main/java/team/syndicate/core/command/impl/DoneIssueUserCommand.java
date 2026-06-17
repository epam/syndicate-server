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
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.HistoryMark;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.service.IMessageHistoryService;
import team.syndicate.core.service.ITicketServiceFactory;
import team.syndicate.core.service.notifier.IResponseNotifier;
import team.syndicate.core.service.notifier.ITeamsBotAdapter;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.core.utils.ChatUtils;

import java.util.Map;
import java.util.Optional;

@Service
public class DoneIssueUserCommand implements ICommand {

    private static final Logger LOG = LoggerFactory.getLogger(DoneIssueUserCommand.class);

    private final IssueDao issueDao;
    private final ChannelDao channelDao;
    private final IMessageHistoryService messageHistoryService;
    private final ITeamsBotAdapter<TeamsResponse> teamsBotAdapter;
    private final ITicketServiceFactory ticketService;
    private final String botName;

    @Autowired
    public DoneIssueUserCommand(
            IssueDao issueDao,
            ChannelDao channelDao,
            IMessageHistoryService messageHistoryService,
            ITeamsBotAdapter teamsBotAdapter, IResponseNotifier responseNotifier,
            ITicketServiceFactory ticketService,
            @Value("${ms.teams.bot.name}") String botName) {
        this.issueDao = issueDao;
        this.channelDao = channelDao;
        this.messageHistoryService = messageHistoryService;
        this.teamsBotAdapter = teamsBotAdapter;
        this.ticketService = ticketService;
        this.botName = botName;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        String message = dto.getMessage();
        String commandAlias = CommandEnum.USER_CLOSE_ISSUE.getAlias();
        if (commandAlias.equalsIgnoreCase(message.trim())) {
            return TeamsResponse.botMessage("Bad request format. Usage: @Syndi close_issue");
        }
        String issueId = null;
        try {
            String requesterEmail = dto.getRequester().getEmail();
            Activity activity = dto.getActivity();
            if (isSupportChannel(activity)) {
                return TeamsResponse.botMessage("This command can be executed only from user channel.");
            }
            Issue issue = dto.getIssue();
            issueId = issue.getId();
            updateIssue(requesterEmail, issue);
            if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(issue.getRemoteTicketId())) {
                ticketService.async().addCommentToIssue(
                        issue.getRemoteTicketId(),
                        "System: Issue marked as DONE by " + requesterEmail
                );
                ticketService.async().transitionIssue(issue.getRemoteTicketId(), "Close", "Done");
            }
            sendClosedNotificationToSupport(dto, issue);
            messageHistoryService.dropHistory(issue.getId());

            String resp = "Issue %s successfully closed.".formatted(issue.getId());
            return TeamsResponse.botMessageWithTemplate(resp,
                    Map.of("response", resp,
                            "issueId", issueId,
                            "botName", botName),
                    AiConstants.Templates.TeamsV2.ISSUE_CLOSED);
        } catch (DataException e) {
            LOG.error("Error marking issue as done: {}", e.getMessage(), e);
            String errTxt = "Failed to close issue. Please try again later.";
            return TeamsResponse.botMessageWithTemplate(errTxt,
                    Map.of("response", errTxt,
                            "issueId", issueId == null ? "unknown" : issueId,
                            "botName", botName),
                    AiConstants.Templates.TeamsV2.ISSUE_CLOSED);
        }
    }

    private void sendClosedNotificationToSupport(ChatRequest dto, Issue issue) {
        String response = "Issue closed by user";
        teamsBotAdapter.publishToThread(
                dto,
                MessageFactory.text(response),
                issue.getSupportTreadId()
        );

    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.USER_CLOSE_ISSUE;
    }

    private void updateIssue(String member, Issue issue) {
        long modificationTime = System.currentTimeMillis();
        issue.setModificationTime(modificationTime);

        issue.getHistoryMarks().add(new HistoryMark(
                modificationTime,
                String.format("Marked as DONE by user %s", member)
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
