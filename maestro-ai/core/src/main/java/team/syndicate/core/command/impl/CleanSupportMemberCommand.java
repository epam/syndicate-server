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

import com.fasterxml.jackson.databind.JsonNode;
import com.microsoft.bot.schema.Activity;
import com.microsoft.bot.schema.Entity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.ICommand;
import team.syndicate.core.dao.SupportScheduleDao;
import team.syndicate.core.model.AadEntry;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.Shift;
import team.syndicate.core.model.SupportSchedule;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.utils.StringUtils;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */
@Service
public class CleanSupportMemberCommand implements ICommand {
    private final ISettingService settingService;
    private final SupportScheduleDao supportScheduleDao;
    private final String botName;

    @Autowired
    public CleanSupportMemberCommand(ISettingService settingService,
                                     SupportScheduleDao supportScheduleDao,
                                     @Value("${ms.teams.bot.name}") String botName) {
        this.settingService = settingService;
        this.supportScheduleDao = supportScheduleDao;
        this.botName = botName;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        Optional<List<String>> value = settingService.getValue(SettingConstants.TEAMS_SUPPORT_USERS);
        if (value.isEmpty()) {
            return TeamsResponse.botMessage("Incorrect support user configuration");
        }
        List<String> users = value.get();
        if (!users.contains(dto.getRequester().getName())) {
            return TeamsResponse.botMessage("User doesn't have permission to manage support channels");
        }
        String message = dto.getMessage();
        String[] split = message.split(CommandEnum.CLEAN_SCHEDULE.getAlias());
        if (split.length < 2) {
            return TeamsResponse.botMessage("Bad request format");
        }

        String parameters = split[1].trim(); // days channel [@mentions...]
        if (StringUtils.isBlank(parameters)) {
            return TeamsResponse.botMessage("Bad request format");
        }

        String daysParam = "";
        int shift = 0;
        if (parameters.contains("}")) {
            daysParam = parameters.substring(0, parameters.indexOf("}") + 1).trim();
            parameters = parameters.substring(parameters.indexOf("}") + 1).trim();
            shift = 1;
        }

        String[] tokens = parameters.split("\\s+");
        if (tokens.length + shift < 2) {
            return TeamsResponse.botMessage("Bad request format");
        }

        if (shift == 0) {
            daysParam = tokens[0].trim().toLowerCase();
        }
        String channel = tokens[1 - shift].trim();

        List<String> days = ChatUtils.parseDays(daysParam);
        if (days.isEmpty()) {
            String available = Arrays.stream(DayOfWeek.values())
                    .map(d -> d.getDisplayName(TextStyle.FULL, Locale.ENGLISH))
                    .collect(Collectors.joining(", "));
            return TeamsResponse.botMessage("Incorrect day(s) of the week. Available values [" + available + "]");
        }

        Mentions mentions = getMentions(dto, message);
        if (mentions.includeRequester()) {
            mentions.mentionedIds().add(dto.getActivity().getFrom().getId());
            mentions.mentionedNames().add(dto.getActivity().getFrom().getName());
        }
        boolean removeSpecificUsers = !mentions.mentionedIds().isEmpty() || !mentions.mentionedNames().isEmpty();

        int totalRemovedShifts = 0;
        int totalRemovedAgents = 0;

        for (String day : days) {
            Optional<SupportSchedule> scheduleOptional = supportScheduleDao.findById(day);
            SupportSchedule schedule = scheduleOptional.orElseGet(() -> new SupportSchedule(day, new ArrayList<>()));

            List<Shift> updated = new ArrayList<>();
            for (Shift s : schedule.getShifts()) {
                if (!s.getChannel().equalsIgnoreCase(channel)) {
                    updated.add(s);
                    continue;
                }
                if (!removeSpecificUsers) {
                    totalRemovedShifts++;
                    continue;
                }
                List<AadEntry> agents = new ArrayList<>(s.getSupportAgents());
                int before = agents.size();
                agents.removeIf(a -> mentions.mentionedIds().contains(a.getId()) || mentions.mentionedNames().contains(a.getName()));
                int after = agents.size();
                totalRemovedAgents += (before - after);

                if (agents.isEmpty()) {
                    totalRemovedShifts++;
                } else {
                    s.setSupportAgents(agents);
                    updated.add(s);
                }
            }

            schedule.setShifts(updated);
            supportScheduleDao.save(schedule);
        }

        if (removeSpecificUsers) {
            return TeamsResponse.botMessage(
                    "Removed " + totalRemovedAgents + " user(s) from " + totalRemovedShifts +
                            " shift(s) for channel " + channel + " on " + String.join(", ", days)
            );
        }
        return TeamsResponse.botMessage(
                "Schedules for channel " + channel + " on " + String.join(", ", days) + " were removed"
        );
    }

    private Mentions getMentions(ChatRequest dto, String message) {
        Activity activity = dto.getActivity();
        boolean includeRequester = message.contains("@self");
        Set<String> mentionedIds = new HashSet<>();
        Set<String> mentionedNames = new HashSet<>();
        for (Entity entity : activity.getEntities()) {
            if (!"mention".equals(entity.getType())) {
                continue;
            }
            Map<String, JsonNode> props = entity.getProperties();
            JsonNode textNode = props.get("text");
            if (textNode != null && ("<at>" + botName + "</at>").equals(textNode.asText())) {
                continue;
            }
            JsonNode mentioned = props.get("mentioned");
            if (mentioned != null) {
                JsonNode id = mentioned.get("id");
                JsonNode name = mentioned.get("name");
                if (id != null) {
                    mentionedIds.add(id.asText());
                }
                if (name != null) {
                    mentionedNames.add(name.asText());
                }
            }
        }
        return new Mentions(includeRequester, mentionedIds, mentionedNames);
    }

    private record Mentions(boolean includeRequester, Set<String> mentionedIds, Set<String> mentionedNames) {
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.CLEAN_SCHEDULE;
    }
}
