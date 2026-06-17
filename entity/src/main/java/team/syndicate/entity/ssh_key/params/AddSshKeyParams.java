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

public class AddSshKeyParams {

    private String name;
    private String publicPart;
    private String cloud;
    private String tenantDisplayName;
    private String regionName;
    private boolean allTenants;
    private String requester;

    public String getName() {
        return name;
    }

    public AddSshKeyParams withName(String name) {
        this.name = name;
        return this;
    }

    public String getPublicPart() {
        return publicPart;
    }

    public AddSshKeyParams withPublicPart(String publicPart) {
        this.publicPart = publicPart;
        return this;
    }

    public String getCloud() {
        return cloud;
    }

    public AddSshKeyParams withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    public AddSshKeyParams withTenantDisplayName(String tenantDisplayName) {
        this.tenantDisplayName = tenantDisplayName;
        return this;
    }

    public String getRegionName() {
        return regionName;
    }

    public AddSshKeyParams withRegionName(String regionName) {
        this.regionName = regionName;
        return this;
    }

    public boolean isAllTenants() {
        return allTenants;
    }

    public AddSshKeyParams withAllTenants(boolean allTenants) {
        this.allTenants = allTenants;
        return this;
    }

    public String getRequester() {
        return requester;
    }

    public AddSshKeyParams withRequester(String requester) {
        this.requester = requester;
        return this;
    }
}
