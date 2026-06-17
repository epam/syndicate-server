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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.ICommand;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.dao.IssueDao;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.model.HistoryMark;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.integration.component.msteams.MsTeamsUtils;
import team.syndicate.utils.CollectionUtils;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Collection;
import java.util.Optional;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */

@Service
public class ReportCommand implements ICommand {
    private static final Logger LOG = LoggerFactory.getLogger(ReportCommand.class);
    private static final DateTimeFormatter INPUT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT).withZone(ZoneId.systemDefault());
    private static final DateTimeFormatter TABLE_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.systemDefault());

    private final IssueDao issueDao;
    private final ChannelDao channelDao;
    private final String botName;

    @Autowired
    public ReportCommand(IssueDao issueDao, ChannelDao channelDao,
                         @Value("${ms.teams.bot.name}") String botName) {
        this.issueDao = issueDao;
        this.botName = botName;
        this.channelDao = channelDao;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        String targetChannelId = ChatUtils.extractChannelId(dto.getActivity());
        Optional<Channel> supportOptional = channelDao.findById(targetChannelId);
        if (supportOptional.isEmpty()) {
            return TeamsResponse.botMessage("Issue report can be received only from support channel");
        }
        String[] parts = dto.getMessage().trim().split("\\s+");
        if (parts.length < 3) {
            return TeamsResponse.botMessage("Incorrect command. Format should be: '" + botName + " get_report dd.MM.yyyy-dd.MM.yyyy'");
        }
        String dateRange = parts[2]; // e.g. "10.03.2025-14.03.2025"
        String[] dateSplit = dateRange.split("-");
        if (dateSplit.length < 2) {
            return TeamsResponse.botMessage("Date range is invalid. Expected format 'dd.MM.yyyy-dd.MM.yyyy'");
        }

        String startDateString = dateSplit[0];
        String endDateString = dateSplit[1];
        long startTime;
        long endTime;
        try {
            startTime = Instant.from(INPUT_DATE_FORMAT.parse(startDateString)).toEpochMilli();
            // add end day to query
            endTime = Instant.from(INPUT_DATE_FORMAT.parse(endDateString)).toEpochMilli() + (24 * 60 * 60 * 1000L) - 1;
        } catch (DateTimeParseException e) {
            LOG.error("Error: invalid date format.", e);
            return TeamsResponse.botMessage("Invalid date format. Expected format 'dd.MM.yyyy-dd.MM.yyyy'");
        }
        Collection<Issue> issuesForDateRange = issueDao.findIssuesForDateRange(startTime, endTime);
        if (CollectionUtils.isEmpty(issuesForDateRange)) {
            return TeamsResponse.botMessage("There no issue for specified period");
        }

        return TeamsResponse.botMessage(buildMarkdownTable(issuesForDateRange));
    }

    public static String buildMarkdownTable(Collection<Issue> issues) {
        int total = issues.size();
        int resolvedCount = 0;
        int channelAccCount = 0;

        // Table header
        StringBuilder sb = new StringBuilder();
        sb.append("| ID | Creation | Modification | Creator | Modificator | Current Ch | Initial Ch | Ch Changed | Status | Redirected | Origin | Support | Ticket |\n");
        sb.append("|---|---|---|---|---|---|---|---|---|---|---|---|\n");

        for (Issue issue : issues) {
            // Mark resolved if status == DONE
            if (issue.getStatus() == IssueStatus.DONE) {
                resolvedCount++;
            }
            int redirectedCount = 0;
            if (issue.getHistoryMarks() != null) {
                for (HistoryMark mark : issue.getHistoryMarks()) {
                    if (mark != null && mark.getDescription() != null
                            && mark.getDescription().contains("Redirected to channel")) {
                        redirectedCount++;
                    }
                }
            }
            boolean channelChanged = (redirectedCount > 0);
            if (redirectedCount == 0) {
                channelAccCount++;
            }
            // Format times
            String creationTimeStr = formatTimestamp(issue.getCreationTime());
            String modificationTimeStr = formatTimestamp(issue.getModificationTime());
            String modificatorName = (issue.getModificator() != null)
                    ? issue.getModificator().getName()
                    : "-";
            String originLinkMd = (issue.getOriginMessageLink() != null && !issue.getOriginMessageLink().isEmpty())
                    ? "[Origin link](" + issue.getOriginMessageLink() + ")"
                    : "-";
            String remoteTicketMd = (issue.getRemoteTicketUrl() != null && !issue.getRemoteTicketUrl().isEmpty())
                    ? "[Ticket url](" + issue.getRemoteTicketUrl() + ")"
                    : "-";
            String supportLinkMd = "none";
            try {
                String[] parts = issue.getSupportTreadId().split(";messageid=");
                String link = MsTeamsUtils.buildMsgUrl(parts[0], parts[1]);
                supportLinkMd = (issue.getSupportTreadId() != null && !issue.getOriginMessageLink().isEmpty())
                        ? "[Support link](" + link + ")"
                        : "-";
            } catch (Exception e) {
                LOG.error("Error while parsing supportLinkMd {}: {}", issue.getId(), e.getMessage());
            }

            // Build the row
            sb.append("|").append(nullSafe(issue.getId())).append("|")
                    .append(nullSafe(creationTimeStr)).append("|")
                    .append(nullSafe(modificationTimeStr)).append("|")
                    .append(nullSafe(issue.getCreator() != null ? issue.getCreator().getName() : "-"))
                    .append("|")
                    .append(nullSafe(modificatorName)).append("|")
                    .append(nullSafe(issue.getChannelName())).append("|")
                    .append(nullSafe(issue.getInitialChannelName())).append("|")
                    .append(channelChanged).append("|")
                    .append(nullSafe(issue.getStatus() != null ? issue.getStatus().toString() : "-"))
                    .append("|")
                    .append(redirectedCount).append("|")
                    .append(originLinkMd).append("|")
                    .append(supportLinkMd).append("|")
                    .append(remoteTicketMd).append("|")
                    .append("\n");
        }

        double resolvedPerc = resolvedCount * 100.0 / total;
        double channelAccPerc = channelAccCount * 100.0 / total;

        sb.append("\r\n");
        sb.append("Resolved: ").append(resolvedCount).append("/").append(total)
                .append(" (").append(String.format("%.0f", resolvedPerc)).append("%)\r\n");
        sb.append("Channel accuracy: ").append(channelAccCount).append("/").append(total)
                .append(" (").append(String.format("%.0f", channelAccPerc)).append("%)\r\n");

        return sb.toString();
    }

    private static String nullSafe(Object val) {
        return val == null ? "-" : val.toString();
    }

    private static String formatTimestamp(long epochMillis) {
        if (epochMillis <= 0) {
            return "-";
        }
        return TABLE_DATE_FORMAT.format(Instant.ofEpochMilli(epochMillis));
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.REPORT;
    }
}
