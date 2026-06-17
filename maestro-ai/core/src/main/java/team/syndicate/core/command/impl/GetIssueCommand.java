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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.ICommand;
import team.syndicate.core.command.exception.DataException;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.dao.IssueDao;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.utils.StringUtils;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class GetIssueCommand implements ICommand {

    private static final Logger LOG = LoggerFactory.getLogger(GetIssueCommand.class);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
            .withZone(ZoneId.systemDefault());

    private final IssueDao issueDao;
    private final ChannelDao channelDao;
    private final ISettingService settingService;

    @Autowired
    public GetIssueCommand(IssueDao issueDao,
                           ChannelDao channelDao,
                           ISettingService settingService) {
        this.issueDao = issueDao;
        this.channelDao = channelDao;
        this.settingService = settingService;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        String message = dto.getMessage();
        String[] split = message.split(CommandEnum.GET_ISSUE.getAlias());
        if (split.length >= 2) {
            return TeamsResponse.botMessage("Bad request. Usage: " + CommandEnum.GET_ISSUE.getExample());
        }

        try {
            String requesterEmail = dto.getRequester().getEmail();

            Activity activity = dto.getActivity();

            boolean supportChannel = isSupportChannel(activity);

            boolean isSupportUser = false;
            if (supportChannel) {
                Optional<List<String>> supportUsersOpt = settingService.getValue(SettingConstants.TEAMS_SUPPORT_USERS);
                if (supportUsersOpt.isPresent()) {
                    List<String> supportUsers = supportUsersOpt.get();
                    isSupportUser = supportUsers.contains(requesterEmail);
                }
            }

            Collection<Issue> issues;
            boolean supportIssue = false;
            if (!supportChannel) {
                long twoWeeksAgo = System.currentTimeMillis() - (14L * 24 * 60 * 60 * 1000);
                issues = issueDao.findUserIssue(requesterEmail).stream()
                        .filter(i -> i.getCreationTime() >= twoWeeksAgo)
                        .collect(Collectors.toList());
            } else {
                supportIssue = true;
                if (isSupportUser) {
                    issues = issueDao.findUndoneIssue();
                } else {
                    issues = issueDao.findAssignedIssue(requesterEmail).stream()
                            .filter(i -> i.getStatus() != IssueStatus.DONE)
                            .toList();
                }
            }
            List<Issue> sortedIssues = issues.stream()
                    .sorted(Comparator.comparingLong(Issue::getCreationTime))
                    .toList();

            String responseMessage = buildIssueListMessage(sortedIssues, supportIssue);
            return TeamsResponse.botMessage(responseMessage);

        } catch (DataException ex) {
            LOG.error("Error retrieving issues: {}", ex.getMessage(), ex);
            return TeamsResponse.botMessage(
                    "Failed to retrieve issues. Please try again later.");
        }
    }

    private boolean isSupportChannel(Activity activity) {
        String targetChannelId = ChatUtils.extractChannelId(activity);
        Optional<Channel> channel = channelDao.findById(targetChannelId);
        return channel.isPresent();
    }

    private String buildIssueListMessage(List<Issue> issues, boolean supportIssue) {
        if (issues.isEmpty()) {
            return "No issues found.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Found ")
                .append(issues.size())
                .append(" issue(s):\n\n");

        // Table header
        sb.append("| Issue ID | Status | Created | Modified | Link |\n");
        sb.append("|----------|--------|---------|----------|------|\n");

        for (Issue issue : issues) {
            sb.append("| ")
                    .append(issue.getId())
                    .append(" | ")
                    .append(getDescription(issue, supportIssue))
                    .append(" | ")
                    .append(DATE_FORMAT.format(Instant.ofEpochMilli(issue.getCreationTime())))
                    .append(" | ")
                    .append(issue.getModificationTime() != 0
                            ? DATE_FORMAT.format(Instant.ofEpochMilli(issue.getModificationTime()))
                            : "None")
                    .append(" | ");
            if (StringUtils.isBlank(issue.getOriginMessageLink())) {
                sb.append("From Email |\n");
            } else {
                sb.append("[Open](")
                        .append(issue.getOriginMessageLink())
                        .append(")")
                        .append(" |\n");
            }
        }

        return sb.toString().trim();
    }

    private static String getDescription(Issue issue, boolean supportIssue) {
        if (supportIssue || issue.getStatus() == IssueStatus.WAITING || issue.getStatus() == IssueStatus.DONE) {
            return issue.getStatus().getDescription();
        }
        return IssueStatus.TRANSACTIONAL_DESCRIPTION;
    }


    @Override
    public CommandEnum getType() {
        return CommandEnum.GET_ISSUE;
    }
}
