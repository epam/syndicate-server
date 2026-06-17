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

package team.syndicate.entity.db.setting;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;

import java.util.Map;

/**
 * @author Serhii Akhmetshin
 * Created: 22/04/2025
 */
@Document(collection = "TenantSettings")
public class TenantSettings implements DbEntity {
    @Field(TenantSettings.Fields.TENANT)
    @JsonProperty(TenantSettings.Fields.TENANT)
    private String tenant;
    @Field(TenantSettings.Fields.KEY)
    @JsonProperty(TenantSettings.Fields.KEY)
    private String key;
    @Field(TenantSettings.Fields.VALUE)
    @JsonProperty(TenantSettings.Fields.VALUE)
    private Map<String, Object> value;

    public String getTenant() {
        return tenant;
    }

    public void setTenant(String tenant) {
        this.tenant = tenant;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public Map<String, Object> getValue() {
        return value;
    }

    public void setValue(Map<String, Object> value) {
        this.value = value;
    }

    public static class Fields {
        public static final String VALUE = "v";
        public static final String TENANT = "t";
        public static final String KEY = "k";
    }
}
