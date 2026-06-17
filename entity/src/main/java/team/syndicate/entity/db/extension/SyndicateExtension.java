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

package team.syndicate.entity.db.extension;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.agent.IPrivateAgentConnectionSource;
import team.syndicate.entity.db.DbEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Document(collection = "SyndicateExtensions")
public class SyndicateExtension implements DbEntity, IPrivateAgentConnectionSource {

    @Id
    private String extensionId;
    @Field(Fields.NAME)
    @JsonProperty(Fields.NAME)
    private String name;
    @Field(Fields.SYNC_QUEUE)
    @JsonProperty(Fields.SYNC_QUEUE)
    private String syncQueue;
    @Field(Fields.ASYNC_QUEUE)
    @JsonProperty(Fields.ASYNC_QUEUE)
    private String asyncQueue;
    @Field(Fields.RESPONSE_QUEUE)
    @JsonProperty(Fields.RESPONSE_QUEUE)
    private String responseQueue;
    @Field(Fields.EXCHANGE_NAME)
    @JsonProperty(Fields.EXCHANGE_NAME)
    private String exchangeName;
    @Field(Fields.SDK_KEY)
    @JsonProperty(Fields.SDK_KEY)
    private String sdkKey;
    @Field(Fields.ADMIN_COMMANDS)
    @JsonProperty(Fields.ADMIN_COMMANDS)
    private List<String> adminCommands = new ArrayList<>();
    @Field(Fields.API_COMMANDS)
    @JsonProperty(Fields.API_COMMANDS)
    private Map<String, SyndicateExtensionApiCommandInfo> apiCommands = new HashMap<>();
    @Field(Fields.TERRAFORM_SENDER_CONFIG)
    @JsonProperty(Fields.TERRAFORM_SENDER_CONFIG)
    private SyndicateExtensionTerraformSenderConfig terraformSenderConfig;

    public String getExtensionId() {
        return extensionId;
    }

    public SyndicateExtension withExtensionId(String extensionId) {
        this.extensionId = extensionId;
        return this;
    }

    public String getName() {
        return name;
    }

    public SyndicateExtension withName(String name) {
        this.name = name;
        return this;
    }

    public String getSyncQueue() {
        return syncQueue;
    }

    public SyndicateExtension withSyncQueue(String syncQueue) {
        this.syncQueue = syncQueue;
        return this;
    }

    public String getAsyncQueue() {
        return asyncQueue;
    }

    public SyndicateExtension withAsyncQueue(String asyncQueue) {
        this.asyncQueue = asyncQueue;
        return this;
    }

    public String getResponseQueue() {
        return responseQueue;
    }

    public SyndicateExtension withResponseQueue(String responseQueue) {
        this.responseQueue = responseQueue;
        return this;
    }

    public String getExchangeName() {
        return exchangeName;
    }

    public SyndicateExtension withExchangeName(String exchangeName) {
        this.exchangeName = exchangeName;
        return this;
    }

    public String getSdkKey() {
        return sdkKey;
    }

    public SyndicateExtension withSdkKey(String sdkKey) {
        this.sdkKey = sdkKey;
        return this;
    }

    public List<String> getAdminCommands() {
        return adminCommands;
    }

    public SyndicateExtension withAdminCommands(List<String> adminCommands) {
        this.adminCommands = adminCommands;
        return this;
    }

    public Map<String, SyndicateExtensionApiCommandInfo> getApiCommands() {
        return apiCommands;
    }

    public SyndicateExtension withApiCommands(Map<String, SyndicateExtensionApiCommandInfo> apiCommands) {
        this.apiCommands = apiCommands;
        return this;
    }

    public SyndicateExtensionTerraformSenderConfig getTerraformSenderConfig() {
        return terraformSenderConfig;
    }

    public SyndicateExtension withTerraformSenderConfig(SyndicateExtensionTerraformSenderConfig terraformSenderConfig) {
        this.terraformSenderConfig = terraformSenderConfig;
        return this;
    }

    @Override
    public ConnectionInfo getConnectionInfo() {
        return new ConnectionInfo(extensionId, sdkKey, syncQueue, asyncQueue, exchangeName, responseQueue);
    }

    public static final class Fields {
        public static final String EXTENSION_ID = "extensionId";
        public static final String NAME = "name";
        public static final String SYNC_QUEUE = "syncQueue";
        public static final String ASYNC_QUEUE = "asyncQueue";
        public static final String RESPONSE_QUEUE = "responseQueue";
        public static final String EXCHANGE_NAME = "exchangeName";
        public static final String SDK_KEY = "sdkKey";
        public static final String ADMIN_COMMANDS = "adminCommands";
        public static final String API_COMMANDS = "apiCommands";
        public static final String TERRAFORM_SENDER_CONFIG = "terraformSenderConfig";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }

    }
}
