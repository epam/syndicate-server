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

package team.syndicate.entity.db.lock;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;

import java.util.Date;
import java.util.UUID;

@Document(collection = "Locks")
public class Lock implements DbEntity {

    @Id
    private String lockId;
    @Field(Fields.TYPE)
    @JsonProperty(Fields.TYPE)
    private String type;
    @Field(Fields.DESCRIPTION)
    @JsonProperty(Fields.DESCRIPTION)
    private String description;
    @Field(Fields.SEALED)
    @JsonProperty(Fields.SEALED)
    private boolean sealed;
    @Field(Fields.EXPIRATION)
    @JsonProperty(Fields.EXPIRATION)
    private Date expiration;
    @Field(Fields.REQUESTER)
    @JsonProperty(Fields.REQUESTER)
    private String requester;

    Lock() {} // for deserialization

    public Lock(String type) {
        this.lockId = UUID.randomUUID().toString();
        this.type = type;
    }

    public String getLockId() {
        return lockId;
    }

    public String getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public boolean isSealed() {
        return sealed;
    }

    public Date getExpiration() {
        return expiration;
    }

    public String getRequester() {
        return requester;
    }

    public void startLock(final String description, final Date expiration, final String requester) {
        this.sealed = true;
        this.description = description;
        this.expiration = expiration;
        this.requester = requester;
    }

    public void finishLock(final String description, final String requester) {
        this.sealed = false;
        this.description = description;
        this.expiration = null;
        this.requester = requester;
    }

    public void prolongLock(final String description, final Date expiration) {
        this.description = description;
        this.expiration = expiration;
    }

    public static final class Fields {

        public static final String LOCK_ID = "lockId";
        public static final String TYPE = "type";
        public static final String DESCRIPTION = "description";
        public static final String SEALED = "sealed";
        public static final String EXPIRATION = "expiration";
        public static final String REQUESTER = "requester";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
