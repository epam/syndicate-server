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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.ICommand;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.dao.IssueDao;
import team.syndicate.core.model.AadEntry;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.service.ITicketServiceFactory;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.utils.StringUtils;

import java.util.Optional;

/**
 * ICommand implementation to update the modification time of an issue to prevent auto-close.
 * Accepts optional issueId; if not provided, resolves by thread. No user message is sent on success.
 */
@Service
public class TouchIssueCommand implements ICommand {
    private static final Logger LOG = LoggerFactory.getLogger(TouchIssueCommand.class);
    private final IssueDao issueDao;
    private final ChannelDao channelDao;
    private final ITicketServiceFactory ticketService;

    @Autowired
    public TouchIssueCommand(IssueDao issueDao, ChannelDao channelDao, ITicketServiceFactory ticketService) {
        this.issueDao = issueDao;
        this.channelDao = channelDao;
        this.ticketService = ticketService;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        Activity activity = dto.getActivity();
        if (!isSupportChannel(activity)) {
            return TeamsResponse.botMessage("Only support channels can manage this issue.");
        }
        String message = dto.getMessage();
        String[] split = message.trim().split("\\s+");
        String commandAlias = CommandEnum.TOUCH_ISSUE.getAlias();
        String issueId = null;
        if (split.length == 3 && split[1].equalsIgnoreCase(commandAlias)) {
            issueId = split[2];
        } else if (split.length != 2 || !split[1].equalsIgnoreCase(commandAlias)) {
            LOG.warn("Bad request format for touch_issue command: {}", message);
            return TeamsResponse.botMessage("Bad request format. Usage: @Syndi touch_issue [issueId]");
        }

        Issue issue = null;
        if (StringUtils.isNotBlank(issueId)) {
            Optional<Issue> byId = issueDao.findById(issueId);
            if (byId.isPresent()) {
                issue = byId.get();
            }
        } else {
            if (dto.getIssue() != null) {
                issue = dto.getIssue();
            } else {
                String threadId = ChatUtils.extractThreadId(dto.getActivity());
                Optional<Issue> byThread = issueDao.findBySupportThread(threadId);
                if (byThread.isPresent()) {
                    issue = byThread.get();
                }
            }
        }
        if (issue == null) {
            LOG.warn("Failed to resolve issue for touch command ");
            return TeamsResponse.botMessage("Failed to find issue(%s) to update modification time.");
        }
        ChannelAccount from = activity.getFrom();
        AadEntry mod = new AadEntry(
                from.getId(),
                from.getName(),
                from.getAadObjectId(),
                from.getRole() != null ? from.getRole().name() : null,
                issue.getCreator().getEmail()
        );
        issue.setModificationTime(System.currentTimeMillis());
        issue.setModificator(mod);
        issueDao.save(issue);
        if (ticketService.sync().isEnabled() && io.maestro3.sdk.internal.util.StringUtils.isNotBlank(issue.getRemoteTicketId())) {
            ticketService.async().addCommentToIssue(issue.getRemoteTicketId(), "System: Touch issue " +
                    "by " + mod.getName());
            String replace = mod.getName().replace(" ", "_").toLowerCase() + "@epam.com";
            ticketService.async().assignIssueByEmail(issue.getRemoteTicketId(), replace);
        }
        return TeamsResponse.botMessage("Issue modification time updated successfully.");
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.TOUCH_ISSUE;
    }

    private boolean isSupportChannel(Activity activity) {
        String targetChannelId = ChatUtils.extractChannelId(activity);
        Optional<Channel> channel = channelDao.findById(targetChannelId);
        return channel.isPresent();
    }
}
