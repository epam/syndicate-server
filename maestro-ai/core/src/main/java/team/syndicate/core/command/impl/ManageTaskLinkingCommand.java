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

import com.fasterxml.jackson.core.type.TypeReference;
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
import team.syndicate.core.model.TaskSourceInformation;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.dao.repository.ICourseDao;
import team.syndicate.entity.db.course.Course;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.utils.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 15/04/2025
 */
@Service
public class ManageTaskLinkingCommand implements ICommand {

    private final ISettingService settingService;
    private final ICourseDao courseDao;
    private final ChannelDao channelDao;

    @Autowired
    public ManageTaskLinkingCommand(ISettingService settingService, ICourseDao courseDao, ChannelDao channelDao) {
        this.settingService = settingService;
        this.courseDao = courseDao;
        this.channelDao = channelDao;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        String message = dto.getMessage();
        String[] split = message.split(CommandEnum.MANAGE_TASK_LINKING.getAlias());
        if (split.length < 2) {
            return TeamsResponse.botMessage("Bad request format. Usage examples: " +
                    CommandEnum.MANAGE_TASK_LINKING.getExample());
        }
        String parameterText = split[1].trim();
        if (StringUtils.isBlank(parameterText)) {
            return TeamsResponse.botMessage("Subcommand is missing. Usage examples: " +
                    CommandEnum.MANAGE_TASK_LINKING.getExample());
        }
        String[] tokens = parameterText.split("\\s+");
        String subCommand = tokens[0].trim().toLowerCase();

        Activity activity = dto.getActivity();
        if (!isSupportChannel(activity)) {
            return TeamsResponse.botMessage("Mapping available only for support channels");
        }

        try {
            return switch (subCommand) {
                case "link" -> handleLink(tokens);
                case "unlink" -> handleUnlink(tokens);
                case "get" -> handleGet(tokens);
                default -> TeamsResponse.botMessage(
                        "Unknown subcommand: " + subCommand +
                                ". Allowed: link, unlink, get"
                );
            };
        } catch (Exception ex) {
            return TeamsResponse.botMessage("Error processing command: " + ex.getMessage());
        }
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.MANAGE_TASK_LINKING;
    }

    private ChatResponse handleLink(String[] tokens) {
        if (tokens.length < 3) {
            return TeamsResponse.botMessage(
                    "Bad request format.\n" +
                            "Usage: @Syndi manage_task_linking link <course_alias> <task_type1> [task_type2 ...]"
            );
        }
        Optional<List<TaskSourceInformation>> sources = settingService.getValue(SettingConstants.TASKS_SOURCE_INFORMATION, new TypeReference<>() {
        });
        if (sources.isEmpty() || sources.get().isEmpty()) {
            return TeamsResponse.botMessage("Tasks sources are not configured");
        }

        String courseAlias = tokens[1].trim();
        Optional<Course> courseOptional = courseDao.findByCourseId(courseAlias);
        if (courseOptional.isEmpty()) {
            return TeamsResponse.botMessage(
                    "Failed to find course by alias " + courseAlias
            );
        }
        Set<String> newTypes = Arrays.stream(tokens)
                .skip(2)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (newTypes.isEmpty()) {
            return TeamsResponse.botMessage("At least one task type must be provided.");
        }

        Set<String> absentTypes = new HashSet<>();
        boolean allTypesValid = sources
                .map(list -> {
                    Set<String> validTypes = list.stream()
                            .map(TaskSourceInformation::getType)
                            .collect(Collectors.toSet());
                    absentTypes.addAll(
                            newTypes.stream()
                                    .filter(type -> !validTypes.contains(type))
                                    .collect(Collectors.toSet())
                    );
                    return absentTypes.isEmpty();
                })
                .orElse(false);
        if (!allTypesValid) {
            return TeamsResponse.botMessage("For [%s] sources is not configured".formatted(String.join(", ", absentTypes)));
        }


        Map<String, List<String>> aliasMap = new HashMap<>();

        try {
            Optional<Map<String, ?>> rawOpt =
                    settingService.getValue(SettingConstants.ALIAS_TO_TASKS_TYPE_MAPPING);

            if (rawOpt.isPresent()) {
                for (Map.Entry<String, ?> entry : rawOpt.get().entrySet()) {
                    Object v = entry.getValue();
                    List<String> list;
                    if (v instanceof List<?> l) {                      // new format
                        list = l.stream()
                                .map(Object::toString)
                                .map(String::trim)
                                .filter(s -> !s.isEmpty())
                                .collect(Collectors.toCollection(ArrayList::new));
                    } else if (v instanceof String s) {                // old CSV string
                        list = Arrays.stream(s.split(","))
                                .map(String::trim)
                                .filter(str -> !str.isEmpty())
                                .collect(Collectors.toCollection(ArrayList::new));
                    } else {
                        throw new IllegalStateException("Unsupported value type: " + v);
                    }
                    aliasMap.put(entry.getKey(), list);
                }
            }
        } catch (Exception ex) {
            aliasMap.clear();
        }

        List<String> merged = aliasMap.computeIfAbsent(courseAlias, k -> new ArrayList<>());
        for (String t : newTypes) {
            if (!merged.contains(t)) {
                merged.add(t);
            }
        }
        settingService.saveSettings(SettingConstants.ALIAS_TO_TASKS_TYPE_MAPPING, aliasMap);

        return TeamsResponse.botMessage(
                "Linked course alias **" + courseAlias + "** to task type(s): " +
                        String.join(", ", merged) + "."
        );
    }

    private ChatResponse handleUnlink(String[] tokens) {
        if (tokens.length < 2) {
            return TeamsResponse.botMessage(
                    "Bad request format. Usage: @Syndi manage_task_linking unlink <course_alias>"
            );
        }
        String courseAlias = tokens[1].trim();
        Optional<Map<String, ?>> aliasToTasksOption =
                settingService.getValue(SettingConstants.ALIAS_TO_TASKS_TYPE_MAPPING);
        if (aliasToTasksOption.isEmpty() || aliasToTasksOption.get().isEmpty()) {
            return TeamsResponse.botMessage("No course alias is linked, nothing to unlink.");
        }

        Map<String, ?> aliasMap = aliasToTasksOption.get();
        if (!aliasMap.containsKey(courseAlias)) {
            return TeamsResponse.botMessage(
                    "Course alias '" + courseAlias + "' not found. Nothing to unlink."
            );
        }
        aliasMap.remove(courseAlias);
        settingService.saveSettings(SettingConstants.ALIAS_TO_TASKS_TYPE_MAPPING, aliasMap);

        return TeamsResponse.botMessage("Unlinked course alias '" + courseAlias + "' successfully.");
    }

    private ChatResponse handleGet(String[] tokens) {
        if (tokens.length > 1) {
            return TeamsResponse.botMessage(
                    "Bad request format. Usage: @Syndi manage_task_linking get"
            );
        }
        Optional<Map<String, ?>> rawOpt =
                settingService.getValue(SettingConstants.ALIAS_TO_TASKS_TYPE_MAPPING);

        if (rawOpt.isEmpty() || rawOpt.get().isEmpty()) {
            return TeamsResponse.botMessage("No course aliases are currently linked.");
        }
        Map<String, List<String>> aliasMap = new LinkedHashMap<>(); // keep insertion order
        for (Map.Entry<String, ?> entry : rawOpt.get().entrySet()) {
            Object v = entry.getValue();
            List<String> list;
            if (v instanceof List<?> l) {               // new format
                list = l.stream()
                        .map(Object::toString)
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.toList());
            } else if (v instanceof String s) {         // old CSV format
                list = Arrays.stream(s.split(","))
                        .map(String::trim)
                        .filter(str -> !str.isEmpty())
                        .collect(Collectors.toList());
            } else {
                list = Collections.emptyList();
            }
            aliasMap.put(entry.getKey(), list);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Current course alias to task type mapping:\n\n");
        sb.append("| Course Alias | Task Type(s) |\n");
        sb.append("|-------------|--------------|\n");

        aliasMap.forEach((courseAlias, taskTypes) -> {
            String joined = String.join(", ", taskTypes);
            sb.append("| ")
                    .append(courseAlias)
                    .append(" | ")
                    .append(joined.isBlank() ? "none" : joined)
                    .append(" |\n");
        });

        return TeamsResponse.botMessage(sb.toString().trim());
    }

    private boolean isSupportChannel(Activity activity) {
        String targetChannelId = ChatUtils.extractChannelId(activity);
        Optional<Channel> channel = channelDao.findById(targetChannelId);
        return channel.isPresent();
    }
}
