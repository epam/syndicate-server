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
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.dao.SupportScheduleDao;
import team.syndicate.core.model.AadEntry;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.Shift;
import team.syndicate.core.model.SupportSchedule;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.core.utils.TimezoneUtils;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.utils.StringUtils;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */

@Service
public class AddSupportMemberCommand implements ICommand {
    private static final Pattern TIME_PATTERN = Pattern.compile("^([0-1]?[0-9]|2[0-3]):([0-5]?[0-9])-([0-1]?[0-9]|2[0-3]):([0-5][0-9])$");
    private final ChannelDao channelDao;
    private final ISettingService settingService;
    private final SupportScheduleDao supportScheduleDao;
    private final String botName;

    @Autowired
    public AddSupportMemberCommand(ChannelDao channelDao, ISettingService settingService,
                                   SupportScheduleDao supportScheduleDao, @Value("${ms.teams.bot.name}") String botName) {
        this.channelDao = channelDao;
        this.settingService = settingService;
        this.supportScheduleDao = supportScheduleDao;
        this.botName = botName;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        String localTimezone = dto.getActivity().getLocalTimezone();
        Optional<List<String>> value = settingService.getValue(SettingConstants.TEAMS_SUPPORT_USERS);
        if (value.isEmpty()) {
            return TeamsResponse.botMessage("Incorrect support user configuration");
        }
        List<String> users = value.get();
        if (!users.contains(dto.getRequester().getName())) {
            return TeamsResponse.botMessage("User doesn't have permission to manage support channels");
        }
        String message = dto.getMessage();
        String[] split = message.split(CommandEnum.ADD_SUPPORT_MEMBER.getAlias());
        if (split.length < 2) {  // [@Syndi]/[days channel time @mention]
            return TeamsResponse.botMessage("Bad request format");
        }
        String parameters = split[1].trim(); // days channel time @mention
        if (StringUtils.isBlank(parameters)) {
            return TeamsResponse.botMessage("Bad request format");
        }
        String daysParam = "";
        int count = 0;
        if (parameters.contains("}")) {
            daysParam = parameters.substring(0, parameters.indexOf("}") + 1).trim();
            parameters = parameters.substring(parameters.indexOf("}") + 1).trim();
            count = 1;
        }
        String[] paramsData = parameters.split(" ");
        if (paramsData.length + count < 4) {
            return TeamsResponse.botMessage("Bad request format");
        }
        if (count == 0) {
            daysParam = paramsData[0].trim().toLowerCase();
        }
        String channel = paramsData[1 - count].trim();
        String time = paramsData[2 - count].trim();
        List<String> days = ChatUtils.parseDays(daysParam);
        if (days.isEmpty()) {
            return TeamsResponse.botMessage(String.format("Incorrect day(s) of the week. Available values [%s]",
                    Arrays.stream(DayOfWeek.values())
                            .map(d -> d.getDisplayName(TextStyle.FULL, Locale.ENGLISH))
                            .collect(Collectors.joining(", "))));
        }
        Optional<Channel> channelByName = channelDao.findChannelByName(channel);
        if (channelByName.isEmpty()) {
            return TeamsResponse.botMessage("Failed to find channel " + channel);
        }
        if (!TIME_PATTERN.matcher(time).matches()) {
            return TeamsResponse.botMessage("Incorrect time slot. Correct format is HH:MM-HH:MM");
        }
        String tzId = Optional.ofNullable(dto.getActivity().getLocalTimezone())
                .orElse("UTC");
        ZoneId userZone = ZoneId.of(tzId);
        String startText = time.split("-")[0];
        String endText = time.split("-")[1];
        LocalTime start = LocalTime.parse(startText);
        LocalTime end = LocalTime.parse(endText);
        if (start.isAfter(end)) {
            return TeamsResponse.botMessage("Incorrect time slot. Start time should be before end time" + channel);
        }
        boolean includeRequester = message.contains("@self");
        Activity activity = dto.getActivity();
        Set<AadEntry> entrySet = new HashSet<>();
        for (Entity entity : activity.getEntities()) {
            if (entity.getType().equals("mention")) {
                Map<String, JsonNode> properties = entity.getProperties();
                JsonNode textNode = properties.get("text");
                if (!textNode.asText().equals("<at>" + botName + "</at>")) {
                    JsonNode node = properties.get("mentioned");
                    JsonNode id = node.get("id");
                    JsonNode name = node.get("name");
                    entrySet.add(new AadEntry(id.asText(), name.asText(), null, null, null));
                }
            }
        }
        if (includeRequester) {
            entrySet.add(new AadEntry(activity.getFrom().getId(), activity.getFrom().getName(), null, null, null));
        }
        for (String day : days) {
            DayOfWeek dow = DayOfWeek.valueOf(day.toUpperCase(Locale.ROOT));
            String utcStart = TimezoneUtils.toUtc(startText, userZone, dow);
            String utcEnd = TimezoneUtils.toUtc(endText, userZone, dow);
            Optional<SupportSchedule> scheduleOptional = supportScheduleDao.findById(day);
            SupportSchedule schedule = scheduleOptional.orElseGet(() -> new SupportSchedule(day, new ArrayList<>()));
            List<Shift> shifts = schedule.getShifts();
            shifts.add(new Shift(utcStart, utcEnd, channel, new ArrayList<>(entrySet)));
            supportScheduleDao.save(schedule);
        }
        return TeamsResponse.botMessage("New support schedule added");
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.ADD_SUPPORT_MEMBER;
    }
}
