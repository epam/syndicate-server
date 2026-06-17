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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.ICommand;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.model.RagContextUpdateResponse;
import team.syndicate.core.service.IContextUpdater;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */

@Service
public class UpdateContextCommand implements ICommand {
    private static final Logger LOG = LoggerFactory.getLogger(UpdateContextCommand.class);
    private final ISettingService settingService;
    private final ReentrantLock executionLock = new ReentrantLock();
    private final ChannelDao channelDao;
    private final IContextUpdater contextUpdater;

    @Autowired
    public UpdateContextCommand(ISettingService settingService,
                                ChannelDao channelDao, IContextUpdater contextUpdater) {
        this.settingService = settingService;
        this.channelDao = channelDao;
        this.contextUpdater = contextUpdater;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        Optional<List<String>> value = settingService.getValue(SettingConstants.TEAMS_SUPPORT_USERS);
        if (value.isEmpty()) {
            return TeamsResponse.botMessage("Incorrect support user configuration");
        }
        List<String> users = value.get();
        if (!users.contains(dto.getRequester().getName())) {
            return TeamsResponse.botMessage("User doesn't have permission to execute this command");
        }
        String targetChannelId = ChatUtils.extractChannelId(dto.getActivity());
        Optional<Channel> supportOptional = channelDao.findById(targetChannelId);
        if (supportOptional.isEmpty()) {
            return TeamsResponse.botMessage("Command can be executed only from support channel");
        }
        if (!executionLock.tryLock()) {
            return TeamsResponse.botMessage("Context update already executed");
        }

        Optional<List<String>> linksForUpdate = settingService.getValue(SettingConstants.RAG_CONTEXT_LINKS);
        if (linksForUpdate.isEmpty()) {
            return TeamsResponse.botMessage("Links for rag context are not configured");
        }
        List<String> links = linksForUpdate.get();//https://kb.epam.com/display/EPMEDAI/Interacting+with+Students
        try {
            RagContextUpdateResponse update = contextUpdater.update(links);
            return TeamsResponse.botMessage("Context update finished.\n " + getMsg(update.getSuccess(), update.getFailed()));
        } catch (Exception ex) {
            if (ex instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            LOG.error("Failed to update context", ex);
            return TeamsResponse.botMessage("Context update failed");
        } finally {
            executionLock.unlock();
        }
    }

    private String getMsg(Map<String, List<String>> success, Map<String, List<String>> failed) {
        StringBuilder result = new StringBuilder();
        if (!success.isEmpty()) {
            result.append(buildMarkdownTable("Success Execution", success));
            result.append("\n");
        }
        if (!failed.isEmpty()) {
            result.append(buildMarkdownTable("Failed Execution", failed));
            result.append("\n");
        }
        if (success.isEmpty() && failed.isEmpty()) {
            result.append("No data to display.");
        }
        return result.toString().trim();
    }

    private String buildMarkdownTable(String title, Map<String, List<String>> data) {
        if (data.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("### ").append(title).append("\n\n");
        sb.append("| Key | Value |\n");
        sb.append("|-----|-------|\n");

        for (Map.Entry<String, List<String>> entry : data.entrySet()) {
            String key = entry.getKey();
            for (String value : entry.getValue()) {
                sb.append("| ")
                        .append(key)
                        .append(" | ")
                        .append(value)
                        .append(" |\n");
            }
        }
        return sb.toString();
    }


    @Override
    public CommandEnum getType() {
        return CommandEnum.UPDATE_CONTEXT;
    }
}
