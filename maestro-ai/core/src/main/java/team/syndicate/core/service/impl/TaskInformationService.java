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

import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.dao.TaskInformationDao;
import team.syndicate.core.model.TaskInformation;
import team.syndicate.core.model.TaskInformationExtended;
import team.syndicate.core.service.IPersistentContextStorage;
import team.syndicate.core.service.ITaskInformationService;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.StringUtils;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author Serhii Akhmetshin
 * Created: 07/04/2025
 */
@Service
public class TaskInformationService implements ITaskInformationService {
    private final IPersistentContextStorage contextStorage;
    private final TaskInformationDao taskInformationDao;
    private final ISettingService settingService;

    @Autowired
    public TaskInformationService(IPersistentContextStorage contextStorage, TaskInformationDao taskInformationDao,
                                  ISettingService settingService) {
        this.contextStorage = contextStorage;
        this.taskInformationDao = taskInformationDao;
        this.settingService = settingService;
    }

    @Override
    public List<TaskInformation> getCourseInformationMeta(String courseAlias) {
        Optional<Map<String, List<String>>> aliasToTasksOption = settingService.getValue(SettingConstants.ALIAS_TO_TASKS_TYPE_MAPPING);
        Map<String, List<String>> aliasToTasks = aliasToTasksOption.orElse(new HashMap<>());
        List<String> taskTypes = aliasToTasks.get(courseAlias);
        if (CollectionUtils.isEmpty(taskTypes)) {
            return Collections.emptyList();
        }
        List<TaskInformation> byType = taskInformationDao.findByTypes(taskTypes);
        byType.sort(Comparator.comparing(TaskInformation::getNumber));
        return byType;
    }

    @Override
    public TaskInformationExtended getTaskInformationByCourse(String taskType, int number) {
        if (StringUtils.isBlank(taskType)){
            return null;
        }
        Optional<TaskInformation> byNumber = taskInformationDao.findByNumber(taskType, number);
        if (byNumber.isEmpty()) {
            return null;
        }
        TaskInformationExtended informationExtended = new TaskInformationExtended(byNumber.get());
        TypeReference<String> stringTypeReference = new TypeReference<>() {
        };
        informationExtended.setComment(contextStorage.get(informationExtended.getCommentStorageKey(), stringTypeReference));
        informationExtended.setInstructions(contextStorage.get(informationExtended.getInstructionStorageKey(), stringTypeReference));
        informationExtended.setDefinition(contextStorage.get(informationExtended.getDefinitionStorageKey(), stringTypeReference));
        return informationExtended;
    }

    @Override
    public TaskInformationExtended getTaskInformationByType(String taskType, int number) {
        Optional<TaskInformation> byNumber = taskInformationDao.findByNumber(taskType, number);
        if (byNumber.isEmpty()) {
            return null;
        }
        TaskInformationExtended informationExtended = new TaskInformationExtended(byNumber.get());
        TypeReference<String> stringTypeReference = new TypeReference<>() {
        };
        informationExtended.setComment(contextStorage.get(informationExtended.getCommentStorageKey(), stringTypeReference));
        informationExtended.setInstructions(contextStorage.get(informationExtended.getInstructionStorageKey(), stringTypeReference));
        informationExtended.setDefinition(contextStorage.get(informationExtended.getDefinitionStorageKey(), stringTypeReference));
        return informationExtended;
    }

    @Override
    public boolean isExist(String taskType, int number) {
        Optional<TaskInformation> byNumber = taskInformationDao.findByNumber(taskType, number);
        return byNumber.isPresent();
    }

    @Override
    public String getTaskInstruction(String courseAlias, int taskNumber) {
        Optional<Map<String, String>> aliasToTasksOption = settingService.getValue(SettingConstants.ALIAS_TO_TASKS_TYPE_MAPPING);
        Map<String, String> aliasToTasks = aliasToTasksOption.orElse(new HashMap<>());
        String taskType = aliasToTasks.get(courseAlias);
        if (StringUtils.isBlank(taskType)) {
            return "";
        }
        String instructionsKey = getInstructionsKey(taskNumber, taskType);
        return contextStorage.get(instructionsKey, new TypeReference<>() {
        });
    }

    @Override
    public String getTaskComment(String courseAlias, int taskNumber) {
        Optional<Map<String, String>> aliasToTasksOption = settingService.getValue(SettingConstants.ALIAS_TO_TASKS_TYPE_MAPPING);
        Map<String, String> aliasToTasks = aliasToTasksOption.orElse(new HashMap<>());
        String taskType = aliasToTasks.get(courseAlias);
        if (StringUtils.isBlank(taskType)) {
            return "";
        }
        String commentKey = getCommentKey(taskNumber, taskType);
        return contextStorage.get(commentKey, new TypeReference<>() {
        });
    }

    @Override
    public boolean addTaskComment(String taskType, int taskNumber, String comment) {
        Optional<TaskInformation> byNumber = taskInformationDao.findByNumber(taskType, taskNumber);
        if (byNumber.isEmpty()) {
            return false;
        }
        String commentKey = getCommentKey(taskNumber, taskType);
        TaskInformation taskInformation = byNumber.get();
        taskInformation.setCommentStorageKey(commentKey);
        taskInformationDao.save(taskInformation);
        contextStorage.put(commentKey, comment);
        return true;
    }


    @Override
    public String getTaskDefinition(String courseAlias, int taskNumber) {
        Optional<Map<String, String>> aliasToTasksOption = settingService.getValue(SettingConstants.ALIAS_TO_TASKS_TYPE_MAPPING);
        Map<String, String> aliasToTasks = aliasToTasksOption.orElse(new HashMap<>());
        String taskType = aliasToTasks.get(courseAlias);
        if (StringUtils.isBlank(taskType)) {
            return "";
        }
        String definitionKey = getDefinitionKey(taskNumber, taskType);
        return contextStorage.get(definitionKey, new TypeReference<>() {
        });
    }

    @Override
    public void dropTasksByType(String type) {
        taskInformationDao.removeByType(type);
    }

    @Override
    public TaskInformation saveTaskData(TaskInformation information, String instructions, String definition) {
        String type = information.getType();
        int taskNumber = information.getNumber();
        String definitionKey = getDefinitionKey(taskNumber, type);
        String instructionsKey = getInstructionsKey(taskNumber, type);

        if (definition != null && !definition.isBlank()) {
            contextStorage.put(definitionKey, definition);
        }
        if (instructions != null && !instructions.isBlank()) {
            contextStorage.put(instructionsKey, instructions);
        }
        information.setDefinitionStorageKey(definitionKey);
        information.setInstructionStorageKey(instructionsKey);
        return taskInformationDao.save(information);
    }

    private String getDefinitionKey(int taskNumber, String taskType) {
        return "task:" + taskType + "-" + taskNumber + "-definition";
    }

    private String getInstructionsKey(int taskNumber, String taskType) {
        return "task:" + taskType + "-" + taskNumber + "-instructions";
    }

    private String getCommentKey(int taskNumber, String taskType) {
        return "task:" + taskType + "-" + taskNumber + "-comment";
    }
}
