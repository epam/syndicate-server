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

package team.syndicate.entity.db.file;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.HashMap;
import java.util.Map;

public class FileInfoStorageData {

    @Field(Fields.STORAGE_TYPE)
    @JsonProperty(Fields.STORAGE_TYPE)
    private FileInfoStorageType storageType;
    @Field(Fields.STORAGE_PARAMS)
    @JsonProperty(Fields.STORAGE_PARAMS)
    private Map<String, Object> storageParams = new HashMap<>();

    public FileInfoStorageType getStorageType() {
        return storageType;
    }

    public FileInfoStorageData withStorageType(FileInfoStorageType storageType) {
        this.storageType = storageType;
        return this;
    }

    public Map<String, Object> getStorageParams() {
        return storageParams;
    }

    public FileInfoStorageData withStorageParams(Map<String, Object> storageParams) {
        this.storageParams = storageParams;
        return this;
    }

    public static final class Fields {
        public static final String STORAGE_TYPE = "storageType";
        public static final String STORAGE_PARAMS = "storageParams";

        // private agent storage params
        public static final String PRIVATE_AGENT_SPREADING = "privateAgentSpreading";
        
        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
