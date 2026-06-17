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
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.service.ITaskInformationService;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.utils.StringUtils;

import java.util.List;
import java.util.Optional;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */

@Service
public class SetTaskCommentCommand implements ICommand {
    private final ISettingService settingService;
    private final ITaskInformationService taskInformationService;

    @Autowired
    public SetTaskCommentCommand(ISettingService settingService,
                                 ITaskInformationService taskInformationService) {
        this.settingService = settingService;
        this.taskInformationService = taskInformationService;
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
        String[] split = message.split(CommandEnum.SET_TASK_COMMENT.getAlias());
        if (split.length < 2) {
            return TeamsResponse.botMessage("Bad request format");
        }

        String parameters = split[1].trim();
        if (StringUtils.isBlank(parameters)) {
            return TeamsResponse.botMessage("Bad request format");
        }
        String[] paramsData = parameters.split(" ", 3);
        if (paramsData.length < 3) {
            return TeamsResponse.botMessage("Bad request format");
        }

        String taskType = paramsData[0].trim();
        String numberStr = paramsData[1].trim();
        String comment = paramsData[2].trim();
        int number;
        try {
            number = Integer.parseInt(numberStr);
        } catch (NumberFormatException e) {
            return TeamsResponse.botMessage("Second parameter must be an integer");
        }
        if (!taskInformationService.isExist(taskType, number)) {
            return TeamsResponse.botMessage("Failed to find task for specified parameters");
        }
        boolean result = taskInformationService.addTaskComment(taskType, number, comment);
        String resultMsg;
        if (result) {
            resultMsg = "Successfully added comment to task";
        } else {
            resultMsg = "Failed to add comment to task";
        }

        return TeamsResponse.botMessage(resultMsg);
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.SET_TASK_COMMENT;
    }
}
