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

package team.syndicate.entity.db.instance;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;

import java.util.HashMap;
import java.util.Map;

@Document(collection = "Instances")
public class Instance implements DbEntity {

    @Id
    private String instanceId;
    @Field(Fields.CLOUD)
    @JsonProperty(Fields.CLOUD)
    private String cloud;
    @Field(Fields.NAME)
    @JsonProperty(Fields.NAME)
    private String instanceName;
    @Field(Fields.TENANT_NAME)
    @JsonProperty(Fields.TENANT_NAME)
    private String tenantName;
    @Field(Fields.TENANT_DISPLAY_NAME)
    @JsonProperty(Fields.TENANT_DISPLAY_NAME)
    private String tenantDisplayName;
    @Field(Fields.REGION_NAME)
    @JsonProperty(Fields.REGION_NAME)
    private String regionName;
    @Field(Fields.OWNER)
    @JsonProperty(Fields.OWNER)
    private String owner;
    @Field(Fields.STATE)
    @JsonProperty(Fields.STATE)
    private String state;
    @Field(Fields.TAGS)
    @JsonProperty(Fields.TAGS)
    private Map<String, String> tags = new HashMap<>();
    @Field(Fields.PRIVATE_IP)
    @JsonProperty(Fields.PRIVATE_IP)
    private String privateIp;
    @Field(Fields.PUBLIC_IP)
    @JsonProperty(Fields.PUBLIC_IP)
    private String publicIp;
    @Field(Fields.PRIVATE_DNS_NAME)
    @JsonProperty(Fields.PRIVATE_DNS_NAME)
    private String privateDnsName;
    @Field(Fields.PUBLIC_DNS_NAME)
    @JsonProperty(Fields.PUBLIC_DNS_NAME)
    private String publicDnsName;

    public String getInstanceId() {
        return instanceId;
    }

    public Instance withInstanceId(String instanceId) {
        this.instanceId = instanceId;
        return this;
    }

    public String getInstanceName() {
        return instanceName;
    }

    public Instance withInstanceName(String instanceName) {
        this.instanceName = instanceName;
        return this;
    }

    public String getCloud() {
        return cloud;
    }

    public Instance withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public String getTenantName() {
        return tenantName;
    }

    public Instance withTenantName(String tenantName) {
        this.tenantName = tenantName;
        return this;
    }

    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    public Instance withTenantDisplayName(String tenantDisplayName) {
        this.tenantDisplayName = tenantDisplayName;
        return this;
    }

    public String getRegionName() {
        return regionName;
    }

    public Instance withRegionName(String regionName) {
        this.regionName = regionName;
        return this;
    }

    public String getOwner() {
        return owner;
    }

    public Instance withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public String getState() {
        return state;
    }

    public Instance withState(String state) {
        this.state = state;
        return this;
    }

    public Map<String, String> getTags() {
        return tags;
    }

    public Instance withTags(Map<String, String> tags) {
        this.tags = tags;
        return this;
    }

    public String getPrivateIp() {
        return privateIp;
    }

    public Instance withPrivateIp(String privateIp) {
        this.privateIp = privateIp;
        return this;
    }

    public String getPublicIp() {
        return publicIp;
    }

    public Instance withPublicIp(String publicIp) {
        this.publicIp = publicIp;
        return this;
    }

    public String getPrivateDnsName() {
        return privateDnsName;
    }

    public Instance withPrivateDnsName(String privateDnsName) {
        this.privateDnsName = privateDnsName;
        return this;
    }

    public String getPublicDnsName() {
        return publicDnsName;
    }

    public Instance withPublicDnsName(String publicDnsName) {
        this.publicDnsName = publicDnsName;
        return this;
    }

    public static class Fields {

        public static final String INSTANCE_ID = "instanceId";
        public static final String CLOUD = "cloud";
        public static final String NAME = "instanceName";
        public static final String TENANT_NAME = "tenantName";
        public static final String TENANT_DISPLAY_NAME = "tenantDisplayName";
        public static final String REGION_NAME = "regionName";
        public static final String OWNER = "owner";
        public static final String STATE = "state";
        public static final String TAGS = "tags";
        public static final String PRIVATE_IP = "privateIp";
        public static final String PUBLIC_IP = "publicIp";
        public static final String PRIVATE_DNS_NAME = "privateDnsName";
        public static final String PUBLIC_DNS_NAME = "publicDnsName";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
