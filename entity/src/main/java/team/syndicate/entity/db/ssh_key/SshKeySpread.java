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

package team.syndicate.entity.db.ssh_key;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.mongodb.core.mapping.Field;

public class SshKeySpread {

    @Field(Fields.CLOUD)
    @JsonProperty(Fields.CLOUD)
    private String cloud;
    @Field(Fields.TENANT_NAME)
    @JsonProperty(Fields.TENANT_NAME)
    private String tenantName;
    @Field(Fields.TENANT_DISPLAY_NAME)
    @JsonProperty(Fields.TENANT_DISPLAY_NAME)
    private String tenantDisplayName;
    @Field(Fields.REGION_NAME)
    @JsonProperty(Fields.REGION_NAME)
    private String regionName;
    @Field(Fields.STATUS)
    @JsonProperty(Fields.STATUS)
    private SshKeySpreadStatus status;
    @Field(Fields.STATUS_MESSAGE)
    @JsonProperty(Fields.STATUS_MESSAGE)
    private String statusMessage;

    public String getCloud() {
        return cloud;
    }

    public SshKeySpread withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public String getTenantName() {
        return tenantName;
    }

    public SshKeySpread withTenantName(String tenantName) {
        this.tenantName = tenantName;
        return this;
    }

    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    public SshKeySpread withTenantDisplayName(String tenantDisplayName) {
        this.tenantDisplayName = tenantDisplayName;
        return this;
    }

    public String getRegionName() {
        return regionName;
    }

    public SshKeySpread withRegionName(String regionName) {
        this.regionName = regionName;
        return this;
    }

    public SshKeySpreadStatus getStatus() {
        return status;
    }

    public SshKeySpread withStatus(SshKeySpreadStatus status) {
        this.status = status;
        return this;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public SshKeySpread withStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
        return this;
    }

    public static final class Fields {
        public static final String CLOUD = "cloud";
        public static final String TENANT_NAME = "tenantName";
        public static final String TENANT_DISPLAY_NAME = "tenantDisplayName";
        public static final String REGION_NAME = "regionName";
        public static final String STATUS = "status";
        public static final String STATUS_MESSAGE = "statusMessage";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
