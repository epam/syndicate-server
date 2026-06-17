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

package team.syndicate.entity.db.region;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.agent.IPrivateAgentConnectionSource;
import team.syndicate.entity.db.DbEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Document(collection = "Regions")
public class Region implements DbEntity, IPrivateAgentConnectionSource {

    @Field(Fields.REGION_ID)
    @JsonProperty(Fields.REGION_ID)
    private String regionId;
    @Field(Fields.NAME)
    @JsonProperty(Fields.NAME)
    private String name;
    @Field(Fields.NATIVE_NAME)
    @JsonProperty(Fields.NATIVE_NAME)
    private String nativeName;
    @Field(Fields.NATIVE_ABBREVIATION)
    @JsonProperty(Fields.NATIVE_ABBREVIATION)
    private String nativeAbbreviation;
    @Field(Fields.CLOUD)
    @JsonProperty(Fields.CLOUD)
    private String cloud;
    @Field(Fields.AVAILABILITY_ZONES)
    @JsonProperty(Fields.AVAILABILITY_ZONES)
    private List<String> availabilityZones = new ArrayList<>();
    @Field(Fields.UNREACHABLE)
    @JsonProperty(Fields.UNREACHABLE)
    private boolean unreachable;
    @Field(Fields.ACTIVE)
    @JsonProperty(Fields.ACTIVE)
    private boolean active;
    @Field(Fields.DEPRECATED)
    @JsonProperty(Fields.DEPRECATED)
    private boolean deprecated;
    @Field(Fields.FIELDS)
    @JsonProperty(Fields.FIELDS)
    private Map<String, Object> fields = new HashMap<>();

    public Region() {
        this.regionId = UUID.randomUUID().toString();
    }

    public String getRegionId() {
        return regionId;
    }

    public String getName() {
        return name;
    }

    public Region withName(String name) {
        this.name = name;
        return this;
    }

    public String getNativeName() {
        return nativeName;
    }

    public Region withNativeName(String nativeName) {
        this.nativeName = nativeName;
        return this;
    }

    public String getNativeAbbreviation() {
        return nativeAbbreviation;
    }

    public Region withNativeAbbreviation(String nativeAbbreviation) {
        this.nativeAbbreviation = nativeAbbreviation;
        return this;
    }

    public String getCloud() {
        return cloud;
    }

    public Region withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public List<String> getAvailabilityZones() {
        return availabilityZones;
    }

    public Region withAvailabilityZones(List<String> availabilityZones) {
        this.availabilityZones = availabilityZones;
        return this;
    }

    public boolean isUnreachable() {
        return unreachable;
    }

    public Region withUnreachable(boolean unreachable) {
        this.unreachable = unreachable;
        return this;
    }

    public boolean isActive() {
        return active;
    }

    public Region withActive(boolean active) {
        this.active = active;
        return this;
    }

    public boolean isDeprecated() {
        return deprecated;
    }

    public Region withDeprecated(boolean deprecated) {
        this.deprecated = deprecated;
        return this;
    }

    public Map<String, Object> getFields() {
        return fields;
    }

    public Region withFields(Map<String, Object> fields) {
        this.fields = fields;
        return this;
    }

    public String getExchangeName() {
        return (String) fields.get(Fields.EXCHANGE_NAME);
    }

    public String getSyncRequestQueue() {
        return (String) fields.get(Fields.SYNC_REQUEST_QUEUE);
    }

    public String getAsyncRequestQueue() {
        return (String) fields.get(Fields.ASYNC_REQUEST_QUEUE);
    }

    public String getSdkAccessKey() {
        return (String) fields.get(Fields.SDK_ACCESS_KEY);
    }

    public String getResponseQueue() {
        return (String) fields.get(Fields.RESPONSE_QUEUE);
    }

    public Map<String, String> getShapeMapping() {
        return (Map<String, String>) fields.get(Fields.SHAPE_MAPPING);
    }

    @Override
    public ConnectionInfo getConnectionInfo() {
        return new ConnectionInfo(name, getSdkAccessKey(), getSyncRequestQueue(), getAsyncRequestQueue(), getExchangeName(), getResponseQueue());
    }

    public static class Fields {
        public static final String REGION_ID = "rId";
        public static final String NAME = "r";
        public static final String NATIVE_NAME = "nn";
        public static final String NATIVE_ABBREVIATION = "na";
        public static final String CLOUD = "c";
        public static final String AVAILABILITY_ZONES = "avz";
        public static final String UNREACHABLE = "unr";
        public static final String ACTIVE = "act";
        public static final String DEPRECATED = "dep";
        public static final String FIELDS = "f";

        // from fields
        public static final String EXCHANGE_NAME = "en";
        public static final String SYNC_REQUEST_QUEUE = "srq";
        public static final String ASYNC_REQUEST_QUEUE = "arq";
        public static final String SDK_ACCESS_KEY = "sak";
        public static final String RESPONSE_QUEUE = "rq";
        public static final String SHAPE_MAPPING = "sm";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
