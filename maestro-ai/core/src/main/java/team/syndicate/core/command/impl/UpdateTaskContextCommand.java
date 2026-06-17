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
import org.apache.commons.io.FileUtils;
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
import team.syndicate.core.model.TaskInformation;
import team.syndicate.core.model.TaskSourceInformation;
import team.syndicate.core.service.ITaskImporter;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.secret.manager.IAiKeySecretManager;
import team.syndicate.terraform.engine.git.manager.IGitManager;
import team.syndicate.terraform.engine.management.git.IGitManagerProvider;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageType;
import team.syndicate.utils.StringUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */

@Service
public class UpdateTaskContextCommand implements ICommand {
    private static final Logger LOG = LoggerFactory.getLogger(UpdateTaskContextCommand.class);
    private static final String ROOT_FOLDER = "/tasks";
    private final ISettingService settingService;
    private final ReentrantLock executionLock = new ReentrantLock();
    private final ChannelDao channelDao;
    private final IGitManagerProvider managerProvider;
    private final IAiKeySecretManager aiKeySecretManager;
    private final ITaskImporter taskImporter;

    @Autowired
    public UpdateTaskContextCommand(ISettingService settingService,
                                    ChannelDao channelDao, IGitManagerProvider managerProvider,
                                    IAiKeySecretManager aiKeySecretManager, ITaskImporter taskImporter) {
        this.settingService = settingService;
        this.channelDao = channelDao;
        this.managerProvider = managerProvider;
        this.aiKeySecretManager = aiKeySecretManager;
        this.taskImporter = taskImporter;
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
        String targetChannelId = ChatUtils.extractChannelId(dto.getActivity());
        Optional<Channel> supportOptional = channelDao.findById(targetChannelId);
        if (supportOptional.isEmpty()) {
            return TeamsResponse.botMessage("Command can be executed only from support channel");
        }
        Optional<List<TaskSourceInformation>> sources = settingService.getValue(SettingConstants.TASKS_SOURCE_INFORMATION, new TypeReference<>() {
        });
        if (sources.isEmpty() || sources.get().isEmpty()) {
            return TeamsResponse.botMessage("Sources for tasks update are not configured");
        }


        if (!executionLock.tryLock()) {
            return TeamsResponse.botMessage("Task update update in progress");
        }
        try {
            Map<String, List<TaskInformation>> update = update(sources.get());
            return TeamsResponse.botMessage("Tasks update finished.\n" + buildTaskInformationTable(update));
        } catch (Exception ex) {
            LOG.error("Failed to update tasks", ex);
            return TeamsResponse.botMessage("Failed to update tasks");
        } finally {
            executionLock.unlock();
        }
    }

    private Map<String, List<TaskInformation>> update(List<TaskSourceInformation> sources) {
        IGitManager gitManager = managerProvider.provideManager(TerraformTemplateStorageType.GITLAB);
        File rootTempDir = safeFile(ROOT_FOLDER);
        Map<String, List<TaskInformation>> result = new HashMap<>();
        try {
            for (TaskSourceInformation source : sources) {
                String type = source.getType();
                String folder = source.getFolder();
                String pathname = ROOT_FOLDER + "/" + type;
                File tasksFolder = safeFile(pathname);
                try {
                    Optional<String> secretOptional = aiKeySecretManager.getSecret(type);
                    if (secretOptional.isEmpty()) {
                        LOG.warn("Failed to find token for tasks with type {}", type);
                        continue;
                    }
                    String secret = secretOptional.get();
                    String branch = source.getBranch();
                    String gitUrl = source.getSourceLink();
                    gitManager.clone(secret.toCharArray(), gitUrl, tasksFolder, branch, folder);
                    if (StringUtils.isNotBlank(folder)) {
                        pathname = pathname + (folder.startsWith("/") ? folder : "/" + folder);
                    }
                    result.put(gitUrl, taskImporter.uploadTaskData(safeFile(pathname), type, source.getOnlyTasks()));
                } catch (Exception ex) {
                    LOG.error("Failed to update tasks with type {}", type);
                } finally {
                    try {
                        FileUtils.deleteDirectory(tasksFolder);
                    } catch (IOException e) {
                        LOG.error("Failed to clean task folder", e);
                    }
                }
            }
        } finally {
            try {
                FileUtils.deleteDirectory(rootTempDir);
            } catch (IOException e) {
                LOG.error("Failed to clean folder", e);
            }
        }
        return result;
    }

    private static File safeFile(String pathname) {
        Path normalized = Paths.get(pathname).normalize();
        Path root = Paths.get(ROOT_FOLDER).normalize();
        if (!normalized.startsWith(root)) {
            throw new IllegalArgumentException("Path traversal detected for: " + pathname);
        }
        return normalized.toFile();
    }

    private String buildTaskInformationTable(Map<String, List<TaskInformation>> data) {
        if (data.isEmpty()) {
            return "No data to display.";
        }

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, List<TaskInformation>> entry : data.entrySet()) {
            String key = entry.getKey();
            List<TaskInformation> taskList = entry.getValue();
            sb.append("### ").append(key).append("\n\n");
            sb.append("| Type | Number | Name |\n");
            sb.append("|------|--------|------|\n");
            for (TaskInformation task : taskList) {
                sb.append("| ")
                        .append(task.getType() == null ? "" : task.getType())
                        .append(" | ")
                        .append(task.getNumber() == null ? "" : task.getNumber())
                        .append(" | ")
                        .append(task.getName() == null ? "" : task.getName())
                        .append(" |\n");
            }
            sb.append("\n");
        }

        return sb.toString().trim();
    }


    @Override
    public CommandEnum getType() {
        return CommandEnum.UPDATE_TASK_CONTEXT;
    }
}
