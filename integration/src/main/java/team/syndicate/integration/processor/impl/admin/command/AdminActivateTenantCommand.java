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

package team.syndicate.integration.processor.impl.admin.command;

public class AdminActivateTenantCommand {

    private String tenantName;
    private String tenantDisplayName;
    private String cloud;
    private String customer;

    public String getTenantName() {
        return tenantName;
    }

    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    public String getCloud() {
        return cloud;
    }

    public String getCustomer() {
        return customer;
    }
}
