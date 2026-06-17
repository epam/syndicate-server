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

package team.syndicate.entity.paas.params;


import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;

import java.util.Map;

public class ActivatePlatformServiceParams {
    
    private String serviceName;
    private String cloud;
    private String tenantDisplayName;
    private String regionName;
    private Map<String, TerraformUserVariable> variables;
    private String requester;
    private int expireAfterHours = -1;


    public String getServiceName() {
        return serviceName;
    }

    public ActivatePlatformServiceParams withServiceName(String serviceName) {
        this.serviceName = serviceName;
        return this;
    }

    public String getCloud() {
        return cloud;
    }

    public ActivatePlatformServiceParams withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    public ActivatePlatformServiceParams withTenantDisplayName(String tenantDisplayName) {
        this.tenantDisplayName = tenantDisplayName;
        return this;
    }

    public String getRegionName() {
        return regionName;
    }

    public ActivatePlatformServiceParams withRegionName(String regionName) {
        this.regionName = regionName;
        return this;
    }

    public Map<String, TerraformUserVariable> getVariables() {
        return variables;
    }

    public ActivatePlatformServiceParams withVariables(Map<String, TerraformUserVariable> variables) {
        this.variables = variables;
        return this;
    }

    public String getRequester() {
        return requester;
    }

    public ActivatePlatformServiceParams withRequester(String requester) {
        this.requester = requester;
        return this;
    }

    public int getExpireAfterHours() {
        return expireAfterHours;
    }

    public ActivatePlatformServiceParams withExpireAfterHours(int expireAfterHours) {
        this.expireAfterHours = expireAfterHours;
        return this;
    }
}
