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

package team.syndicate.entity.db.application;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Document("Applications")
public class Application implements DbEntity {

    @Field(Fields.APPLICATION_ID)
    @JsonProperty(Fields.APPLICATION_ID)
    private String applicationId;
    @Field(Fields.CUSTOMER_ID)
    @JsonProperty(Fields.CUSTOMER_ID)
    private String customerId;
    @Field(Fields.TYPE)
    @JsonProperty(Fields.TYPE)
    private String type;
    @Field(Fields.DESCRIPTION)
    @JsonProperty(Fields.DESCRIPTION)
    private String description;
    @Field(Fields.SECRET_PATH)
    @JsonProperty(Fields.SECRET_PATH)
    private String secretPath;
    @Field(Fields.META)
    @JsonProperty(Fields.META)
    private Map<String, Object> meta = new HashMap<>();
    @Field(Fields.CREATION_TIMESTAMP)
    @JsonProperty(Fields.CREATION_TIMESTAMP)
    private Long creationTimestamp;
    @Field(Fields.UPDATE_TIMESTAMP)
    @JsonProperty(Fields.UPDATE_TIMESTAMP)
    private Long updateTimestamp;
    @Field(Fields.DELETED)
    @JsonProperty(Fields.DELETED)
    private boolean deleted;
    @Field(Fields.DELETION_TIMESTAMP)
    @JsonProperty(Fields.DELETION_TIMESTAMP)
    private Long deletionTimestamp;

    public Application() {
        this.applicationId = UUID.randomUUID().toString();
        this.creationTimestamp = System.currentTimeMillis();
    }

    public String getApplicationId() {
        return applicationId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public Application withCustomerId(String customerId) {
        this.customerId = customerId;
        return this;
    }

    public String getType() {
        return type;
    }

    public Application withType(String type) {
        this.type = type;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public Application withDescription(String description) {
        this.description = description;
        return this;
    }

    public String getSecretPath() {
        return secretPath;
    }

    public Application withSecretPath(String secretPath) {
        this.secretPath = secretPath;
        return this;
    }

    public Map<String, Object> getMeta() {
        return meta;
    }

    public Application withMeta(Map<String, Object> meta) {
        this.meta = meta;
        return this;
    }

    public Long getCreationTimestamp() {
        return creationTimestamp;
    }

    public Long getUpdateTimestamp() {
        return updateTimestamp;
    }

    public Application withUpdateTimestamp(Long updateTimestamp) {
        this.updateTimestamp = updateTimestamp;
        return this;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public Application withDeleted(boolean deleted) {
        this.deleted = deleted;
        return this;
    }

    public Long getDeletionTimestamp() {
        return deletionTimestamp;
    }

    public Application withDeletionTimestamp(Long deletionTimestamp) {
        this.deletionTimestamp = deletionTimestamp;
        return this;
    }

    public static final class Fields {
        public static final String APPLICATION_ID = "aid";
        public static final String CUSTOMER_ID = "cid";
        public static final String TYPE = "t";
        public static final String DESCRIPTION = "descr";
        public static final String SECRET_PATH = "sec";
        public static final String META = "meta";
        public static final String CREATION_TIMESTAMP = "ct";
        public static final String UPDATE_TIMESTAMP = "ut";
        public static final String DELETED = "d";
        public static final String DELETION_TIMESTAMP = "dt";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }

        public static final class Meta {

            public static final String ACCOUNT_NUMBER = "accountNumber";
            public static final String ROLE_NAME = "roleName";
            public static final String TENANT_ID = "tenantId";
            public static final String CLIENT_ID = "clientId";
            public static final String CERTIFICATE_THUMBPRINT = "certificateThumbprint";
            public static final String VAULT_TRANSIT_KEY_NAME = "vaultTransitKeyName";

            private Meta() {
                throw new UnsupportedOperationException("Class is not designed for an instantiation");
            }
        }
    }
}
