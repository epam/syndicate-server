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
import team.syndicate.core.command.AccessType;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.ICommand;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.utils.ChatUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */

@Service
public class HelpCommand implements ICommand {
    private final ChannelDao channelDao;

    @Autowired
    public HelpCommand(ChannelDao channelDao) {
        this.channelDao = channelDao;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        String channelId = ChatUtils.extractChannelId(dto.getActivity());
        Optional<Channel> channel = channelDao.findById(channelId);
        boolean isSupport = channel.isPresent();
        List<CommandEnum> availableCommands = Arrays.stream(CommandEnum.values())
                .filter(c -> !c.isDisabled())
                .filter(c -> c.getType() == AccessType.ALL || (isSupport && c.getType() == AccessType.SUPPORT)
                        || (!isSupport && c.getType() == AccessType.USER))
                .toList();
        StringBuilder markdownBuilder = new StringBuilder();

        for (CommandEnum command : availableCommands) {
            markdownBuilder.append("### ").append(command.getAlias()).append("\n")
                    .append("- **Description:** ").append(command.getHelp()).append("\n")
                    .append("- **Example:** `").append(command.getExample()).append("`\n\n")
                    .append("---").append("\n");
        }

        return TeamsResponse.botMessage(markdownBuilder.toString());

    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.HELP;
    }
}
