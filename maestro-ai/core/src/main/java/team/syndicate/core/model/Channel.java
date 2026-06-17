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

import java.util.Map;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */

@Document("Channels")
public class Channel implements DbEntity {
    @Id
    private String id;
    private boolean support;
    private String name;
    private String description;
    private String commandAlias;
    private String messageLink;
    private String targetChannelId;
    private Map<String, Object> meta;

    public Channel(boolean support, String name, String commandAlias, String messageLink,
                   String id, Map<String, Object> meta, String description, String targetChannelId) {
        this.support = support;
        this.targetChannelId = targetChannelId;
        this.name = name;
        this.description = description;
        this.commandAlias = commandAlias;
        this.messageLink = messageLink;
        this.id = id;
        this.meta = meta;
    }

    public Channel() {
    }

    public void setTargetChannelId(String targetChannelId) {
        this.targetChannelId = targetChannelId;
    }

    public String getTargetChannelId() {
        return targetChannelId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isSupport() {
        return support;
    }

    public void setSupport(boolean support) {
        this.support = support;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCommandAlias() {
        return commandAlias;
    }

    public void setCommandAlias(String commandAlias) {
        this.commandAlias = commandAlias;
    }

    public String getMessageLink() {
        return messageLink;
    }

    public void setMessageLink(String messageLink) {
        this.messageLink = messageLink;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Map<String, Object> getMeta() {
        return meta;
    }

    public void setMeta(Map<String, Object> meta) {
        this.meta = meta;
    }
}
