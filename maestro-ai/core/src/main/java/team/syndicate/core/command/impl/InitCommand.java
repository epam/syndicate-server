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
public class InitCommand implements ICommand {
    private final ChannelDao channelDao;
    private final ISettingService settingService;

    @Autowired
    public InitCommand(ChannelDao channelDao, ISettingService settingService) {
        this.channelDao = channelDao;
        this.settingService = settingService;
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
        String[] split = message.split(CommandEnum.INIT_CHANNEL.getAlias());
        if (split.length < 2) {
            return TeamsResponse.botMessage("Bad request format");
        }
        String parameters = split[1].trim();
        if (StringUtils.isBlank(parameters)) {
            return TeamsResponse.botMessage("Bad request format");
        }
        String[] paramsData = parameters.split(" ");
        if (paramsData.length < 2) {
            return TeamsResponse.botMessage("Bad request format");
        }
        String name = paramsData[0].trim();
        paramsData[0] = "";
        String description = String.join(" ", paramsData);
        Activity activity = dto.getActivity();
        Channel channel = new Channel();
        String targetChannelId = ChatUtils.extractChannelId(activity);
        channel.setTargetChannelId(targetChannelId);
        channel.setMessageLink(activity.getServiceUrl());
        channel.setName(name.toLowerCase());
        channel.setDescription(description.trim());
        channel.setSupport(true);
        channel.setId(targetChannelId);
        channelDao.delete(channel);
        channelDao.save(channel);
        return TeamsResponse.botMessage("Channel with name " + name + " was set to configuration");
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.INIT_CHANNEL;
    }
}
