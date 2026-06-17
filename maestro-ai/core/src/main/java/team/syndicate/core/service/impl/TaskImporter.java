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

package team.syndicate.core.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.model.TaskInformation;
import team.syndicate.core.service.IPersistentContextStorage;
import team.syndicate.core.service.ITaskImporter;
import team.syndicate.core.service.ITaskInformationService;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 15/04/2025
 */
@Service
public class TaskImporter implements ITaskImporter {
    private static final Logger LOG = LoggerFactory.getLogger(TaskImporter.class);
    private final ITaskInformationService taskInformationService;

    @Autowired
    public TaskImporter(ITaskInformationService taskInformationService) {
        this.taskInformationService = taskInformationService;
    }


    @Override
    public List<TaskInformation> uploadTaskData(File tasksFolder,
                                                String type,
                                                List<String> onlyTasks) {
        if (tasksFolder == null || !tasksFolder.exists() || !tasksFolder.isDirectory()) {
            return Collections.emptyList();
        }

        taskInformationService.dropTasksByType(type);

        File[] subDirs = tasksFolder.listFiles(File::isDirectory);
        if (subDirs == null) {
            return Collections.emptyList();
        }

        Map<String, File> dirByName = Arrays.stream(subDirs)
                .collect(Collectors.toMap(File::getName, f -> f));

        boolean filterMode = onlyTasks != null && !onlyTasks.isEmpty();

        List<TaskInformation> results = new ArrayList<>();
        Set<Integer> usedNumbers = new HashSet<>();
        int generatedNumber = 1;

        Collection<String> foldersToProcess;
        if (filterMode) {
            foldersToProcess = onlyTasks;
        } else {
            foldersToProcess = dirByName.keySet().stream()
                    .filter(name -> name.toLowerCase().startsWith("task"))
                    .sorted()
                    .collect(Collectors.toList());
        }

        for (String folderName : foldersToProcess) {
            File taskDir = dirByName.get(folderName);
            if (taskDir == null) {
                continue;
            }

            File defEn = new File(taskDir, "definition/en");
            if (!defEn.exists() || !defEn.isDirectory()) {
                continue;
            }

            Integer taskNumber;
            if (filterMode) {
                taskNumber = generatedNumber++;
            } else {
                taskNumber = parseDigitsSuffix(folderName.substring(4));
                if (taskNumber == null || usedNumbers.contains(taskNumber)) {
                    continue;
                }
            }
            usedNumbers.add(taskNumber);

            String taskName = readFileIfExists(new File(defEn, "name.txt"));
            String definition = readFileIfExists(new File(defEn, "definition.md"));
            String instructions = readFileIfExists(new File(defEn, "instructions.md"));

            TaskInformation info = new TaskInformation();
            info.setType(type);
            info.setNumber(taskNumber);
            info.setName(taskName);
            results.add(taskInformationService.saveTaskData(info, instructions, definition));
        }

        return results;
    }

    private Integer parseDigitsSuffix(String suffix) {
        if (suffix.isEmpty() || !suffix.chars().allMatch(Character::isDigit)) {
            return null;
        }
        try {
            return Integer.parseInt(suffix);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private String readFileIfExists(File file) {
        if (file.exists() && file.isFile()) {
            try {
                return Files.readString(file.toPath(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                LOG.error("Failed to read file {}", file.getName(), e);
            }
        }
        return null;
    }
}
