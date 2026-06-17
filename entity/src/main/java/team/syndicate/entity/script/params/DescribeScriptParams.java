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

package team.syndicate.entity.script.params;

public class DescribeScriptParams {
    
    private String cloud;
    private String tenantDisplayName;
    private String scriptName;
    private String owner;

    public String getCloud() {
        return cloud;
    }

    public DescribeScriptParams withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    public DescribeScriptParams withTenantDisplayName(String tenantDisplayName) {
        this.tenantDisplayName = tenantDisplayName;
        return this;
    }

    public String getScriptName() {
        return scriptName;
    }

    public DescribeScriptParams withScriptName(String scriptName) {
        this.scriptName = scriptName;
        return this;
    }

    public String getOwner() {
        return owner;
    }

    public DescribeScriptParams withOwner(String owner) {
        this.owner = owner;
        return this;
    }
}
