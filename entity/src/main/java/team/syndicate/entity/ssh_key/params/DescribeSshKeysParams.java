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

package team.syndicate.entity.ssh_key.params;

public class DescribeSshKeysParams {
    
    private String cloud;
    private String keyName;
    private String tenantDisplayName;
    private String regionName;
    private final String owner;

    public DescribeSshKeysParams(String owner) {
        this.owner = owner;
    }

    public String getCloud() {
        return cloud;
    }

    public DescribeSshKeysParams withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public String getKeyName() {
        return keyName;
    }

    public DescribeSshKeysParams withKeyName(String keyName) {
        this.keyName = keyName;
        return this;
    }

    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    public DescribeSshKeysParams withTenantDisplayName(String tenantDisplayName) {
        this.tenantDisplayName = tenantDisplayName;
        return this;
    }

    public String getRegionName() {
        return regionName;
    }

    public DescribeSshKeysParams withRegionName(String regionName) {
        this.regionName = regionName;
        return this;
    }

    public String getOwner() {
        return owner;
    }
}
