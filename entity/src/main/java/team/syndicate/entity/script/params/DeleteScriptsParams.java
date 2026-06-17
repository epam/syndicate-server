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

import java.util.Set;

public class DeleteScriptsParams {
    
    private String cloud;
    private String tenantDisplayName;
    private Set<String> scriptNames;
    private String owner;

    public String getCloud() {
        return cloud;
    }

    public DeleteScriptsParams withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    public DeleteScriptsParams withTenantDisplayName(String tenantDisplayName) {
        this.tenantDisplayName = tenantDisplayName;
        return this;
    }

    public Set<String> getScriptNames() {
        return scriptNames;
    }

    public DeleteScriptsParams withScriptNames(Set<String> scriptNames) {
        this.scriptNames = scriptNames;
        return this;
    }

    public String getOwner() {
        return owner;
    }

    public DeleteScriptsParams withOwner(String owner) {
        this.owner = owner;
        return this;
    }
}
