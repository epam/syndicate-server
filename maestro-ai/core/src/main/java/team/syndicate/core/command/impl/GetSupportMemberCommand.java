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

import org.springframework.beans.factory.annotation.Autowired;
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
import team.syndicate.utils.CollectionUtils;

import java.time.DayOfWeek;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */

@Service
public class GetSupportMemberCommand implements ICommand {
    private final ChannelDao channelDao;
    private final SupportScheduleDao supportScheduleDao;

    @Autowired
    public GetSupportMemberCommand(ChannelDao channelDao,
                                   SupportScheduleDao supportScheduleDao) {
        this.channelDao = channelDao;
        this.supportScheduleDao = supportScheduleDao;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        String channelId = ChatUtils.extractChannelId(dto.getActivity());
        Optional<Channel> byId = channelDao.findById(channelId);
        if (byId.isEmpty()) {
            return TeamsResponse.botMessage("Command can be executed only in support channels");
        }
        String message = dto.getMessage();
        String[] split = message.split(CommandEnum.GET_SCHEDULE.getAlias());
        if (split.length < 2) {  // [@Syndi]/[day]
            return TeamsResponse.botMessage("Bad request format");
        }
        String day = split[1].trim().toLowerCase(); // day
        if (!isValidDayOfWeek(day)) {
            return TeamsResponse.botMessage(String.format("Incorrect day of the week. Available values [%s]",
                    Arrays.stream(DayOfWeek.values())
                            .map(d -> d.getDisplayName(TextStyle.FULL, Locale.ENGLISH))
                            .collect(Collectors.joining(", "))));
        }
        String tzId = Optional.ofNullable(dto.getActivity().getLocalTimezone())
                .orElse("UTC");
        ZoneId userZone = ZoneId.of(tzId);
        DayOfWeek dow = DayOfWeek.valueOf(day.toUpperCase(Locale.ROOT));

        Optional<SupportSchedule> scheduleOptional = supportScheduleDao.findById(day);
        SupportSchedule scheduleForDay = scheduleOptional.orElse(new SupportSchedule());
        List<Shift> shifts = scheduleForDay.getShifts();
        if (CollectionUtils.isEmpty(shifts)) {
            return TeamsResponse.botMessage("There are no shifts for " + day);
        }
        StringBuilder result = new StringBuilder();
        result.append("| Channel | Local Time (" + tzId + ") | UTC Time | On Duty |\n");
        result.append("|---|---|---|---|\n");
        for (Shift shift : shifts) {
            String localStart = TimezoneUtils.toLocal(shift.getStart(), userZone, dow);
            String localEnd = TimezoneUtils.toLocal(shift.getEnd(), userZone, dow);

            String agents = shift.getSupportAgents().stream()
                    .map(AadEntry::getName)
                    .collect(Collectors.joining(", "));

            result.append(String.format(
                    "| %s | %s–%s | %s–%s | %s |\n",
                    shift.getChannel(),
                    localStart, localEnd,
                    shift.getStart(), shift.getEnd(),
                    agents));
        }

        return TeamsResponse.botMessage(result.toString());
    }

    public static boolean isValidDayOfWeek(String input) {
        for (DayOfWeek day : DayOfWeek.values()) {
            if (input.equalsIgnoreCase(day.getDisplayName(TextStyle.FULL, Locale.ENGLISH))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.GET_SCHEDULE;
    }
}
