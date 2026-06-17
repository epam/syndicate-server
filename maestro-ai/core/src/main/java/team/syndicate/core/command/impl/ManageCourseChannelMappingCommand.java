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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.ICommand;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.dao.repository.ICourseDao;
import team.syndicate.entity.db.course.Course;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.utils.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @author Serhii Akhmetshin
 * Created: 22/08/2025
 */
@Service
public class ManageCourseChannelMappingCommand implements ICommand {

    private final ISettingService settingService;
    private final ICourseDao courseDao;
    private final ChannelDao channelDao;

    @Autowired
    public ManageCourseChannelMappingCommand(ISettingService settingService,
                                             ICourseDao courseDao,
                                             ChannelDao channelDao) {
        this.settingService = settingService;
        this.courseDao = courseDao;
        this.channelDao = channelDao;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        String message = dto.getMessage();
        String[] split = message.split(CommandEnum.MANAGE_COURSE_CHANNEL.getAlias());
        if (split.length < 2) {
            return TeamsResponse.botMessage("Bad request format. Usage examples: " +
                    CommandEnum.MANAGE_COURSE_CHANNEL.getExample());
        }
        String params = split[1].trim();
        if (StringUtils.isBlank(params)) {
            return TeamsResponse.botMessage("Subcommand is missing. Usage examples: " +
                    CommandEnum.MANAGE_COURSE_CHANNEL.getExample());
        }
        String[] tokens = params.split("\\s+");
        String sub = tokens[0].trim().toLowerCase();

        Activity activity = dto.getActivity();
        if (!isSupportChannel(activity)) {
            return TeamsResponse.botMessage("Mapping available only for support channels");
        }

        try {
            return switch (sub) {
                case "link" -> handleLink(tokens);
                case "unlink" -> handleUnlink(tokens);
                case "get" -> handleGet(tokens);
                default -> TeamsResponse.botMessage("Unknown subcommand: " + sub + ". Allowed: link, unlink, get");
            };
        } catch (Exception ex) {
            return TeamsResponse.botMessage("Error processing command: " + ex.getMessage());
        }
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.MANAGE_COURSE_CHANNEL;
    }

    private ChatResponse handleLink(String[] tokens) {
        if (tokens.length < 3) {
            return TeamsResponse.botMessage(
                    "Bad request format.\n" +
                            "Usage: @Syndi manage_course_channel link <course_alias> <channel_alias>"
            );
        }
        String courseAlias = tokens[1].trim();
        String channelAlias = tokens[2].trim();

        // validate course
        Optional<Course> courseOpt = courseDao.findByCourseId(courseAlias);
        if (courseOpt.isEmpty()) {
            return TeamsResponse.botMessage("Failed to find course by alias " + courseAlias);
        }

        // validate channel
        Optional<Channel> channelOpt = channelDao.findChannelByName(channelAlias);
        if (channelOpt.isEmpty()) {
            return TeamsResponse.botMessage("Failed to find channel " + channelAlias);
        }

        Map<String, String> mapping = new HashMap<>();
        try {
            Optional<Map<String, String>> rawOpt = settingService.getValue(SettingConstants.AI_COURSE_TO_CHANNEL_MAPPING);
            rawOpt.ifPresent(mapping::putAll);
        } catch (Exception ignore) {
            mapping.clear();
        }

        mapping.put(courseAlias, channelAlias);
        settingService.saveSettings(SettingConstants.AI_COURSE_TO_CHANNEL_MAPPING, mapping);

        return TeamsResponse.botMessage(
                "Linked course alias **" + courseAlias + "** to channel alias **" + channelAlias + "**."
        );
    }

    private ChatResponse handleUnlink(String[] tokens) {
        if (tokens.length < 2) {
            return TeamsResponse.botMessage(
                    "Bad request format. Usage: @Syndi manage_course_channel unlink <course_alias>"
            );
        }
        String courseAlias = tokens[1].trim();

        Optional<Map<String, String>> rawOpt =
                settingService.getValue(SettingConstants.AI_COURSE_TO_CHANNEL_MAPPING);
        if (rawOpt.isEmpty() || rawOpt.get().isEmpty()) {
            return TeamsResponse.botMessage("No course-channel mappings, nothing to unlink.");
        }
        Map<String, String> raw = rawOpt.get();
        if (!raw.containsKey(courseAlias)) {
            return TeamsResponse.botMessage("Course alias '" + courseAlias + "' not found. Nothing to unlink.");
        }

        Map<String, String> mapping = new HashMap<>(rawOpt.get());
        mapping.remove(courseAlias);
        settingService.saveSettings(SettingConstants.AI_COURSE_TO_CHANNEL_MAPPING, mapping);

        return TeamsResponse.botMessage("Unlinked course alias '" + courseAlias + "' successfully.");
    }

    private ChatResponse handleGet(String[] tokens) {
        if (tokens.length > 1) {
            return TeamsResponse.botMessage(
                    "Bad request format. Usage: @Syndi manage_course_channel get"
            );
        }
        Optional<Map<String, String>> rawOpt =
                settingService.getValue(SettingConstants.AI_COURSE_TO_CHANNEL_MAPPING);

        if (rawOpt.isEmpty() || rawOpt.get().isEmpty()) {
            return TeamsResponse.botMessage("No course → channel mappings yet.");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Current course alias to channel alias mapping:\n\n");
        sb.append("| Course Alias | Channel Alias |\n");
        sb.append("|--------------|---------------|\n");
        rawOpt.get().forEach((k, v) -> {
            String ch = v == null ? "" : v.trim();
            sb.append("| ").append(k).append(" | ").append(ch.isBlank() ? "none" : ch).append(" |\n");
        });
        return TeamsResponse.botMessage(sb.toString().trim());
    }

    private boolean isSupportChannel(Activity activity) {
        String targetChannelId = ChatUtils.extractChannelId(activity);
        Optional<Channel> channel = channelDao.findById(targetChannelId);
        return channel.isPresent();
    }
}
