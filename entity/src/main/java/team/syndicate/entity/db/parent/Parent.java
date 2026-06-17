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

package team.syndicate.entity.db.parent;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Document(collection = "Parents")
public class Parent implements DbEntity {

    @Field(Fields.PARENT_ID)
    @JsonProperty(Fields.PARENT_ID)
    private String parentId;
    @Field(Fields.CUSTOMER_ID)
    @JsonProperty(Fields.CUSTOMER_ID)
    private String customerId;
    @Field(Fields.APPLICATION_ID)
    @JsonProperty(Fields.APPLICATION_ID)
    private String applicationId;
    @Field(Fields.TYPE)
    @JsonProperty(Fields.TYPE)
    private String type;
    @Field(Fields.DESCRIPTION)
    @JsonProperty(Fields.DESCRIPTION)
    private String description;
    @Field(Fields.META)
    @JsonProperty(Fields.META)
    private Map<String, Object> meta = new HashMap<>();
    @Field(Fields.CREATION_TIMESTAMP)
    @JsonProperty(Fields.CREATION_TIMESTAMP)
    private Long creationTimeStamp;
    @Field(Fields.UPDATE_TIMESTAMP)
    @JsonProperty(Fields.UPDATE_TIMESTAMP)
    private Long updateTimeStamp;
    @Field(Fields.DELETED)
    @JsonProperty(Fields.DELETED)
    private boolean deleted;
    @Field(Fields.DELETION_TIMESTAMP)
    @JsonProperty(Fields.DELETION_TIMESTAMP)
    private Long deletionTimestamp;

    public Parent() {
        this.parentId = UUID.randomUUID().toString();
        this.creationTimeStamp = System.currentTimeMillis();
    }

    public String getParentId() {
        return parentId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public Parent withCustomerId(String customerId) {
        this.customerId = customerId;
        return this;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public Parent withApplicationId(String applicationId) {
        this.applicationId = applicationId;
        return this;
    }

    public String getType() {
        return type;
    }

    public Parent withType(String type) {
        this.type = type;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public Parent withDescription(String description) {
        this.description = description;
        return this;
    }

    public Map<String, Object> getMeta() {
        return meta;
    }

    public Parent withMeta(Map<String, Object> meta) {
        this.meta = meta;
        return this;
    }

    public Long getCreationTimeStamp() {
        return creationTimeStamp;
    }

    public Long getUpdateTimeStamp() {
        return updateTimeStamp;
    }

    public Parent withUpdateTimeStamp(Long updateTimeStamp) {
        this.updateTimeStamp = updateTimeStamp;
        return this;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public Parent withDeleted(boolean deleted) {
        this.deleted = deleted;
        return this;
    }

    public Long getDeletionTimestamp() {
        return deletionTimestamp;
    }

    public Parent withDeletionTimestamp(Long deletionTimestamp) {
        this.deletionTimestamp = deletionTimestamp;
        return this;
    }

    public static class Fields {
        public static final String PARENT_ID = "pid";
        public static final String CUSTOMER_ID = "cid";
        public static final String APPLICATION_ID = "aid";
        public static final String TYPE = "t";
        public static final String DESCRIPTION = "descr";
        public static final String META = "meta";
        public static final String CREATION_TIMESTAMP = "ct";
        public static final String UPDATE_TIMESTAMP = "ut";
        public static final String DELETED = "d";
        public static final String DELETION_TIMESTAMP = "dt";
        // Meta Keys
        public static final String PRIMARY_PARENT_ID = "primaryParentId";
        public static final String REGION = "region";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
