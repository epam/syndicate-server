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

package team.syndicate.core.service;

import team.syndicate.core.model.TaskInformation;
import team.syndicate.core.model.TaskInformationExtended;

import java.util.List;

/**
 * @author Serhii Akhmetshin
 * Created: 07/04/2025
 */
public interface ITaskInformationService {
    List<TaskInformation> getCourseInformationMeta(String courseAlias);

    TaskInformationExtended getTaskInformationByCourse(String courseAlias, int number);

    TaskInformationExtended getTaskInformationByType(String type, int number);

    boolean isExist(String taskType, int number);

    String getTaskInstruction(String courseAlias, int taskNumber);

    String getTaskComment(String courseAlias, int taskNumber);

    boolean addTaskComment(String type, int taskNumber, String comment);

    String getTaskDefinition(String courseAlias, int taskNumber);

    TaskInformation saveTaskData(TaskInformation information, String instructions, String definition);

    void dropTasksByType(String type);
}
