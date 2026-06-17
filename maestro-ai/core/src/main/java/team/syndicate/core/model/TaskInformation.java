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

package team.syndicate.core.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import team.syndicate.entity.db.DbEntity;

/**
 * @author Serhii Akhmetshin
 * Created: 08/04/2025
 */
@Document("TaskInformation")
public class TaskInformation implements DbEntity {
    @Id
    private String id;
    private String type;
    private Integer number;
    private String name;
    private String instructionStorageKey;
    private String definitionStorageKey;
    private String commentStorageKey;

    public TaskInformation() {
    }

    public TaskInformation(TaskInformation information) {
        this.id = information.id;
        this.type = information.type;
        this.number = information.number;
        this.name = information.name;
        this.instructionStorageKey = information.instructionStorageKey;
        this.definitionStorageKey = information.definitionStorageKey;
        this.commentStorageKey = information.commentStorageKey;
    }

    public String getCommentStorageKey() {
        return commentStorageKey;
    }

    public void setCommentStorageKey(String commentStorageKey) {
        this.commentStorageKey = commentStorageKey;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getInstructionStorageKey() {
        return instructionStorageKey;
    }

    public void setInstructionStorageKey(String instructionStorageKey) {
        this.instructionStorageKey = instructionStorageKey;
    }

    public String getDefinitionStorageKey() {
        return definitionStorageKey;
    }

    public void setDefinitionStorageKey(String definitionStorageKey) {
        this.definitionStorageKey = definitionStorageKey;
    }
}
