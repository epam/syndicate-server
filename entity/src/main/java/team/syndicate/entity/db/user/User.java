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

package team.syndicate.entity.db.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;

@Document(collection = "Users")
public class User implements DbEntity {

    @Id
    private String id;
    @Field(Fields.EMAIL)
    @JsonProperty(Fields.EMAIL)
    private String email;
    @Field(Fields.AAD_ID)
    @JsonProperty(Fields.AAD_ID)
    private String aad;
    @Field(Fields.NAME)
    @JsonProperty(Fields.NAME)
    private String name;
    @Field(Fields.CHAT_ID)
    @JsonProperty(Fields.CHAT_ID)
    private String chatId;
    @Field(Fields.CUSTOMER_NAME)
    @JsonProperty(Fields.CUSTOMER_NAME)
    private String customerName;
    @Field(Fields.SUPPORT)
    @JsonProperty(Fields.SUPPORT)
    private boolean support;

    public String getId() {
        return id;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAad(String aad) {
        this.aad = aad;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setChatId(String chatId) {
        this.chatId = chatId;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setSupport(boolean support) {
        this.support = support;
    }

    public String getEmail() {
        return email;
    }

    public String getAad() {
        return aad;
    }

    public String getName() {
        return name;
    }

    public String getChatId() {
        return chatId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public boolean isSupport() {
        return support;
    }

    public static final class Fields {
        public static final String ID = "id";
        public static final String EMAIL = "e";
        public static final String AAD_ID = "aad";
        public static final String NAME = "name";
        public static final String CHAT_ID = "chatId";
        public static final String CUSTOMER_NAME = "c";
        public static final String SUPPORT = "s";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
