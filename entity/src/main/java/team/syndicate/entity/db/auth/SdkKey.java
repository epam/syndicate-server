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

package team.syndicate.entity.db.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;

@Document(collection = "SdkKeys")
public class SdkKey implements DbEntity {

    @Field(Fields.ACCESS_KEY)
    @JsonProperty(Fields.ACCESS_KEY)
    private String accessKey;
    @Field(Fields.SECRET_KEY)
    @JsonProperty(Fields.SECRET_KEY)
    private String secretKey;
    @Field(Fields.EXPIRATION)
    @JsonProperty(Fields.EXPIRATION)
    private long expiration;
    @Field(Fields.PRINCIPAL)
    @JsonProperty(Fields.PRINCIPAL)
    private String principal;
    @Field(Fields.DESCRIPTION)
    @JsonProperty(Fields.DESCRIPTION)
    private String description;

    public String getAccessKey() {
        return accessKey;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public long getExpiration() {
        return expiration;
    }

    public String getPrincipal() {
        return principal;
    }

    public String getDescription() {
        return description;
    }

    public static final class Fields {
        public static final String ACCESS_KEY = "accessKey";
        public static final String SECRET_KEY = "secretKey";
        public static final String EXPIRATION = "expiration";
        public static final String PRINCIPAL = "principal";
        public static final String DESCRIPTION = "description";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
