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

package team.syndicate.core.scheduler;

import com.fasterxml.jackson.core.type.TypeReference;
import com.microsoft.bot.builder.MessageFactory;
import com.microsoft.bot.schema.Activity;
import com.microsoft.bot.schema.TextFormatTypes;
import io.maestro3.sdk.internal.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import team.syndicate.core.command.exception.DataException;
import team.syndicate.core.dao.IssueDao;
import team.syndicate.core.model.AutocloseTicketSetting;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatType;
import team.syndicate.core.model.EmailResponse;
import team.syndicate.core.model.HistoryMark;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.service.IMessageHistoryService;
import team.syndicate.core.service.ITicketServiceFactory;
import team.syndicate.core.service.IWorkingCalendar;
import team.syndicate.core.service.notifier.IResponseNotifier;
import team.syndicate.core.service.notifier.ITeamsBotAdapter;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.entity.db.user.User;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author Serhii Akhmetshin
 * Created: 12/03/2025
 */
@Component
public class TicketResolver {
    private static final Logger LOG = LoggerFactory.getLogger(TicketResolver.class);
    private static final TypeReference<AutocloseTicketSetting> SETTING_REFERENCE = new TypeReference<>() {
    };
    private final IssueDao issueDao;
    private final ITeamsBotAdapter<TeamsResponse> teamsBotAdapter;
    private final ITicketServiceFactory ticketService;
    private final ISettingService settingService;
    private final IMessageHistoryService messageHistoryService;
    private final String botName;
    private final String botTenantId;
    private final IResponseNotifier responseNotifier;
    private final IWorkingCalendar workingCalendar;

    @Autowired
    public TicketResolver(IssueDao issueDao, ITeamsBotAdapter<TeamsResponse> teamsBotAdapter,
                          ITicketServiceFactory ticketService, ISettingService settingService,
                          IMessageHistoryService messageHistoryService,
                          @Value("${ms.teams.bot.name}") String botName,
                          @Value("${ms.teams.bot.tenant}") String botTenantId,
                          IResponseNotifier responseNotifier, IWorkingCalendar workingCalendar) {
        this.issueDao = issueDao;
        this.botName = botName;
        this.botTenantId = botTenantId;
        this.teamsBotAdapter = teamsBotAdapter;
        this.ticketService = ticketService;
        this.settingService = settingService;
        this.messageHistoryService = messageHistoryService;
        this.responseNotifier = responseNotifier;
        this.workingCalendar = workingCalendar;
    }

    @Scheduled(fixedDelay = 300_000, initialDelay = 60_000)
    public void execute() {
        LOG.info("Starting outdated ticket scheduler");
        Optional<AutocloseTicketSetting> autocloseTicketSettingOpt = settingService.getValue(SettingConstants.AI_OUTDATED_TICKET_SETTING, SETTING_REFERENCE);
        if (autocloseTicketSettingOpt.isEmpty()) {
            LOG.info("Outdated ticket configuration not found, skipping execution");
            return;
        }
        if (!autocloseTicketSettingOpt.get().isEnabled()) {
            LOG.info("Outdated ticket scheduler - disabled");
            return;
        }

        AutocloseTicketSetting ticketSetting = autocloseTicketSettingOpt.get();
        long now = System.currentTimeMillis();
        Collection<Issue> undoneIssues = issueDao.findUndoneIssue();
        LOG.info("Outdated ticket scheduler found {} issues to process", undoneIssues.size());
        int reminderCount = 0;
        int closeCount = 0;
        int resetCount = 0;
        for (Issue undoneIssue : undoneIssues) {
            long workHoursSinceChange =
                    workingCalendar.workingHoursBetween(undoneIssue.getModificationTime(), now);

            if (workHoursSinceChange < ticketSetting.getHoursToWarning()) {
                resetReminder(undoneIssue);
                resetCount++;
                continue;
            }

            if (undoneIssue.getAutocloseReminderTime() == 0) {
                sendReminderToSupport(undoneIssue, ticketSetting);
                reminderCount++;
                continue;
            }

            long workHoursSinceReminder =
                    workingCalendar.workingHoursBetween(undoneIssue.getAutocloseReminderTime(), now);

            if (workHoursSinceReminder >= ticketSetting.getHoursAfterWarning()) {
                closeIssue(undoneIssue);
                closeCount++;
            }
        }
        LOG.info("Outdated ticket scheduler finished. " +
                "Reminders sent: {}, " +
                "Issues closed: {}, " +
                "Reminders reset: {}", reminderCount, closeCount, resetCount);
    }

    private void resetReminder(Issue undoneIssue) {
        if (undoneIssue.getAutocloseReminderTime() != 0) {
            undoneIssue.setAutocloseReminderTime(0);
            issueDao.save(undoneIssue);
            LOG.info("Reset outdated for {}", undoneIssue.getId());
        }
    }

    private void sendReminderToSupport(Issue undoneIssue, AutocloseTicketSetting ticketSetting) {
        String supportTreadId = undoneIssue.getSupportTreadId();
        undoneIssue.setAutocloseReminderTime(System.currentTimeMillis());
        try {
            if (StringUtils.isNotBlank(supportTreadId)) {
                if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(undoneIssue.getRemoteTicketId())) {
                    ticketService.async().addCommentToIssue(undoneIssue.getRemoteTicketId(),
                            "System: Send auto-close notification by System");
                }
                String serviceUrl = AiConstants.DEFAULT_TEAMS_SERVICE_URL_PATTERN.formatted(botTenantId);
                Activity activity = Activity.createMessageActivity();
                activity.setTextFormat(TextFormatTypes.XML);
                activity.setText("Issue will be closed in %sh due to inactivity".formatted(ticketSetting.getHoursAfterWarning()));
                activity = ChatUtils.attachMention(activity, undoneIssue.getModificator());
                teamsBotAdapter.publishToThread(serviceUrl, activity, supportTreadId);
            } else {
                LOG.info("No support thread found for issue {}, skipping reminder", undoneIssue.getId());
            }
        } catch (DataException ex) {
            LOG.error("Failed to send reminder to support for issue {}", undoneIssue.getId(), ex);
        }
        issueDao.save(undoneIssue);
    }

    protected void closeIssue(Issue undoneIssue) {
        updateIssue(undoneIssue);
        try {
            String response = "Issue closed by system due to inactivity. If you have any unresolved questions, " +
                    "please create a new issue.";
            if (ticketService.sync().isEnabled() && StringUtils.isNotBlank(undoneIssue.getRemoteTicketId())) {
                ticketService.async().addLabels(undoneIssue.getRemoteTicketId(), List.of(AiConstants.TicketMarkers.SOLVED_SYSTEM));
                ticketService.async().addCommentToIssue(undoneIssue.getRemoteTicketId(), "System: Issue mark as DONE " +
                        "by System");
                ticketService.async().transitionIssue(undoneIssue.getRemoteTicketId(), "Close", "Done");
            }
            String serviceUrl = AiConstants.DEFAULT_TEAMS_SERVICE_URL_PATTERN.formatted(botTenantId);
            if (StringUtils.isNotBlank(undoneIssue.getSupportTreadId())) {
                teamsBotAdapter.publishToThread(serviceUrl,
                        MessageFactory.text(response),
                        undoneIssue.getSupportTreadId());
            }
            if (undoneIssue.getIssueSource() == ChatType.BOT_MESSAGE) {
                teamsBotAdapter.publishToThread(serviceUrl,
                        MessageFactory.text(response),
                        undoneIssue.getRequestTreadId());
            } else {
                ChatRequest emailRequest = new ChatRequest();
                emailRequest.setId(null);
                emailRequest.setIssue(undoneIssue);
                User receiver = new User();
                receiver.setEmail(undoneIssue.getCreator().getEmail());
                emailRequest.setRequester(receiver);
                String remainder = ChatType.EMAIL.getRemainder(botName);
                Map<String, Object> dataForTemplate = new HashMap<>();
                dataForTemplate.put("response", response);
                dataForTemplate.put("remainder", remainder);
                EmailResponse emailResponse = EmailResponse.botMessageWithTemplate(
                        response,
                        dataForTemplate,
                        AiConstants.Templates.Email.DEFAULT_TEMPLATE
                );
                responseNotifier.send(emailRequest, emailResponse);
            }
        } catch (DataException ex) {
            LOG.error("Failed to close issue {}", undoneIssue.getId(), ex);
        }
        messageHistoryService.dropHistory(undoneIssue.getId());
    }

    private void updateIssue(Issue issue) {
        long modificationTime = System.currentTimeMillis();
        issue.setModificationTime(modificationTime);
        issue.getHistoryMarks().add(new HistoryMark(modificationTime,
                "Marked as DONE by System"));
        issue.setStatus(IssueStatus.DONE);
        issueDao.save(issue);
    }
}
