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

import com.microsoft.bot.schema.ChannelAccount;
import io.maestro3.sdk.internal.util.StringUtils;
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
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.model.HistoryMark;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.core.service.ITicketServiceFactory;
import team.syndicate.core.utils.ChatUtils;

import java.util.Optional;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */

@Service
public class EnableChatModeCommand implements ICommand {
    private final IssueDao issueDao;
    private final ChannelDao channelDao;
    private final ITicketServiceFactory ticketService;

    @Autowired
    public EnableChatModeCommand(IssueDao issueDao, ChannelDao channelDao,
                                 ITicketServiceFactory ticketService) {
        this.issueDao = issueDao;
        this.channelDao = channelDao;
        this.ticketService = ticketService;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        String targetChannelId = ChatUtils.extractChannelId(dto.getActivity());
        Optional<Channel> supportOptional = channelDao.findById(targetChannelId);
        if (supportOptional.isEmpty()) {
            return TeamsResponse.botMessage("Chat mode can be enabled only from support channel");
        }
        String targetThreadId = ChatUtils.extractThreadId(dto.getActivity());
        Optional<Issue> issueOptional = issueDao.findBySupportThread(targetThreadId);
        if (issueOptional.isEmpty()) {
            return TeamsResponse.botMessage("Can't find issue related to this thread. Please execute command in thread with undone issue");
        }
        Issue issue = issueOptional.get();
        if (issue.isChatMode()) {
            return TeamsResponse.botMessage("Chat mode already enabled");
        }
        ChannelAccount from = dto.getActivity().getFrom();
        AadEntry modificator = new AadEntry(from.getId(), from.getName(), from.getAadObjectId(), from.getRole() != null ? from.getRole().name() : null, null);
        issue.setModificator(modificator);
        long modificationTime = System.currentTimeMillis();
        issue.setModificationTime(modificationTime);
        issue.getHistoryMarks().add(new HistoryMark(modificationTime,
                String.format("Chat opened by %s", dto.getActivity().getFrom().getName())));
        issue.setStatus(IssueStatus.CHAT_OPEN);
        issue.setChatMode(true);
        issueDao.save(issue);
        if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(issue.getRemoteTicketId())) {
            ticketService.async().addCommentToIssue(issue.getRemoteTicketId(), "System: Enabled chat mode " +
                    "by " + modificator.getName());
            String replace = modificator.getName().replace(" ", "_").toLowerCase() + "@epam.com";
            ticketService.async().assignIssueByEmail(issue.getRemoteTicketId(), replace);
            ticketService.async().transitionIssue(issue.getRemoteTicketId(), "Start Progress", null);
        }
        return TeamsResponse.botMessage("Enabled chat mode. Please note, that all messages in this thread will be redirected to user");
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.OPEN_CHAT;
    }
}
