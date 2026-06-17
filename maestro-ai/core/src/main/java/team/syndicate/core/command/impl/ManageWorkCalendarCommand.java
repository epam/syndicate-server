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
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.dao.WorkCalendarDayDao;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.model.WorkCalendarDay;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.utils.StringUtils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 08/08/2025
 */
@Service
public class ManageWorkCalendarCommand implements ICommand {
    private static final Logger LOG = LoggerFactory.getLogger(ManageWorkCalendarCommand.class);
    private final WorkCalendarDayDao dao;
    private final ChannelDao channelDao;

    @Autowired
    public ManageWorkCalendarCommand(WorkCalendarDayDao dao, ChannelDao channelDao) {
        this.dao = dao;
        this.channelDao = channelDao;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        String message = dto.getMessage();
        String[] split = message.split(CommandEnum.MANAGE_WORK_CALENDAR.getAlias());
        if (split.length < 2) {
            return TeamsResponse.botMessage("Bad request format. Usage examples: " +
                    CommandEnum.MANAGE_WORK_CALENDAR.getExample());
        }
        String params = split[1].trim();
        if (params.isEmpty()) {
            return TeamsResponse.botMessage("Subcommand is missing. Allowed: add, remove, get");
        }

        String[] tokens = params.split("\\s+");
        String sub = tokens[0].toLowerCase();

        if (!isSupportChannel(dto.getActivity())) {
            return TeamsResponse.botMessage("Work calendar configuration is allowed only in support channels.");
        }

        try {
            return switch (sub) {
                case "add" -> handleAdd(tokens);
                case "remove" -> handleRemove(tokens);
                case "get" -> handleGet(tokens);
                default -> TeamsResponse.botMessage("Unknown subcommand: " + sub + ". Allowed: add, remove, get");
            };
        } catch (Exception ex) {
            LOG.error("failed to process manage_work_calendar command", ex);
            return TeamsResponse.botMessage("Error: " + ex.getMessage());
        }
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.MANAGE_WORK_CALENDAR;
    }

    private ChatResponse handleAdd(String[] tokens) {
        if (tokens.length < 3) {
            return TeamsResponse.botMessage("Bad format. Usage: @Syndi manage_work_calendar add <yyyy-MM-dd> <work|off> [comment]");
        }
        LocalDate date;
        try {
            date = LocalDate.parse(tokens[1]);
        } catch (DateTimeParseException ex) {
            return TeamsResponse.botMessage("Invalid date format. Expected yyyy-MM-dd");
        }
        boolean working;
        String flag = tokens[2].toLowerCase();
        if (flag.equals("work") || flag.equals("working") || flag.equals("true")) {
            working = true;
        } else if (flag.equals("off") || flag.equals("holiday") || flag.equals("false")) {
            working = false;
        } else {
            return TeamsResponse.botMessage("Second argument must be 'work' or 'off'");
        }

        String comment = tokens.length > 3 ?
                String.join(" ", java.util.Arrays.copyOfRange(tokens, 3, tokens.length)).trim() : null;

        dao.upsertOverride(date, working, comment);
        return TeamsResponse.botMessage("Saved override: **" + date + "** → " + (working ? "working" : "off") +
                (StringUtils.isNotBlank(comment) ? " (" + comment + ")" : ""));
    }

    private ChatResponse handleRemove(String[] tokens) {
        if (tokens.length < 2) {
            return TeamsResponse.botMessage("Bad format. Usage: @Syndi manage_work_calendar remove <yyyy-MM-dd>");
        }
        LocalDate date;
        try {
            date = LocalDate.parse(tokens[1]);
        } catch (DateTimeParseException ex) {
            return TeamsResponse.botMessage("Invalid date format. Expected yyyy-MM-dd");
        }
        long deleted = dao.removeOverride(date);
        if (deleted == 0) {
            return TeamsResponse.botMessage("No override found for " + date);
        }
        return TeamsResponse.botMessage("Removed override for " + date);
    }

    private ChatResponse handleGet(String[] tokens) {
        Integer yearFilter = null;
        if (tokens.length == 2) {
            try {
                yearFilter = Integer.parseInt(tokens[1]);
            } catch (NumberFormatException ex) {
                return TeamsResponse.botMessage("Invalid year: " + tokens[1]);
            }
        } else if (tokens.length > 2) {
            return TeamsResponse.botMessage("Bad format. Usage: @Syndi manage_work_calendar get [year]");
        }
        List<WorkCalendarDay> list = new ArrayList<>(dao.findAll());
        if (yearFilter != null) {
            Integer finalYearFilter = yearFilter;
            list = list.stream()
                    .filter(d -> d.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate().getYear() == finalYearFilter)
                    .collect(Collectors.toList());
        }
        if (list.isEmpty()) {
            return TeamsResponse.botMessage("No overrides found" + (yearFilter != null ? " for year " + yearFilter : "") + ".");
        }
        list.sort(Comparator.comparing(d -> d.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()));

        String table = list.stream()
                .map(d -> "| " + d.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate() + " | " + (d.isWorking() ? "work" : "off") + " | " +
                        (StringUtils.isBlank(d.getComment()) ? "-" : d.getComment()) + " |")
                .collect(Collectors.joining("\n"));
        String header = "| Date | Status | Comment |\n|------|--------|---------|\n";
        return TeamsResponse.botMessage("Overrides:\n\n" + header + table);
    }

    private boolean isSupportChannel(Activity activity) {
        String channelId = ChatUtils.extractChannelId(activity);
        Optional<Channel> ch = channelDao.findById(channelId);
        return ch.isPresent();
    }
}
