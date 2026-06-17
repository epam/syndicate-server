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

package team.syndicate.entity.db.reporting;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;

import java.util.Date;
import java.util.UUID;

@Document(collection = "UserMailTemplates")
public class UserMailTemplate implements DbEntity {

    @Id
    private String id;
    @Field(Fields.OWNER)
    @JsonProperty(Fields.OWNER)
    private String owner;
    @Field(Fields.NOTIFICATION_ID)
    @JsonProperty(Fields.NOTIFICATION_ID)
    private String notificationId;
    @Field(Fields.DESCRIPTION)
    @JsonProperty(Fields.DESCRIPTION)
    private String description;
    @Field(Fields.CREATED_AT)
    @JsonProperty(Fields.CREATED_AT)
    private Date createdAt;
    @Field(Fields.UPDATED_AT)
    @JsonProperty(Fields.UPDATED_AT)
    private Date updatedAt;

    public UserMailTemplate() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = new Date();
    }

    public String getId() {
        return id;
    }                                

    public String getOwner() {
        return owner;
    }

    public UserMailTemplate withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public UserMailTemplate withNotificationId(String notificationId) {
        this.notificationId = notificationId;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public UserMailTemplate withDescription(String description) {
        this.description = description;
        return this;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public UserMailTemplate withUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }
    
    public static final class Fields {
        
        public static final String ID = "id";
        public static final String OWNER = "owner";
        public static final String NOTIFICATION_ID = "notificationId";
        public static final String DESCRIPTION = "description";
        public static final String CREATED_AT = "createdAt";
        public static final String UPDATED_AT = "updatedAt";
        
        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
