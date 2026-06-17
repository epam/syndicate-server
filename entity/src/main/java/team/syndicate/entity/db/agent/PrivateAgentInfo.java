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

package team.syndicate.entity.db.agent;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.agent.IPrivateAgentConnectionSource;
import team.syndicate.entity.db.DbEntity;

import java.util.List;
import java.util.Map;

@Document(collection = "PrivateAgents")
public class PrivateAgentInfo implements DbEntity, IPrivateAgentConnectionSource {

    @Id
    private String agentId;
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
    @Field(Fields.INFO)
    @JsonProperty(Fields.INFO)
    private Map<String /*cloud*/, List<PrivateAgentRegionInfo> /*regions*/> info;
    @Field(Fields.FORCE_UPDATE)
    @JsonProperty(Fields.FORCE_UPDATE)
    private boolean forceUpdate;

    public String getAgentId() {
        return agentId;
    }

    public PrivateAgentInfo withAgentId(String agentId) {
        this.agentId = agentId;
        return this;
    }

    public String getName() {
        return name;
    }

    public PrivateAgentInfo withName(String name) {
        this.name = name;
        return this;
    }

    public String getSyncQueue() {
        return syncQueue;
    }

    public PrivateAgentInfo withSyncQueue(String syncQueue) {
        this.syncQueue = syncQueue;
        return this;
    }

    public String getAsyncQueue() {
        return asyncQueue;
    }

    public PrivateAgentInfo withAsyncQueue(String asyncQueue) {
        this.asyncQueue = asyncQueue;
        return this;
    }

    public String getResponseQueue() {
        return responseQueue;
    }

    public PrivateAgentInfo withResponseQueue(String responseQueue) {
        this.responseQueue = responseQueue;
        return this;
    }

    public String getExchangeName() {
        return exchangeName;
    }

    public PrivateAgentInfo withExchangeName(String exchangeName) {
        this.exchangeName = exchangeName;
        return this;
    }

    public String getSdkKey() {
        return sdkKey;
    }

    public PrivateAgentInfo withSdkKey(String sdkKey) {
        this.sdkKey = sdkKey;
        return this;
    }

    public Map<String, List<PrivateAgentRegionInfo>> getInfo() {
        return info;
    }

    public PrivateAgentInfo withInfo(Map<String, List<PrivateAgentRegionInfo>> info) {
        this.info = info;
        return this;
    }

    public boolean isForceUpdate() {
        return forceUpdate;
    }

    public PrivateAgentInfo withForceUpdate(boolean forceUpdate) {
        this.forceUpdate = forceUpdate;
        return this;
    }

    @Override
    public ConnectionInfo getConnectionInfo() {
        return new ConnectionInfo(agentId, sdkKey, syncQueue, asyncQueue, exchangeName, responseQueue);
    }

    public static final class Fields {
        public static final String AGENT_ID = "agentId";
        public static final String NAME = "name";
        public static final String SYNC_QUEUE = "syncQueue";
        public static final String ASYNC_QUEUE = "asyncQueue";
        public static final String RESPONSE_QUEUE = "responseQueue";
        public static final String EXCHANGE_NAME = "exchangeName";
        public static final String SDK_KEY = "sdkKey";
        public static final String INFO = "info";
        public static final String FORCE_UPDATE = "forceUpdate";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
