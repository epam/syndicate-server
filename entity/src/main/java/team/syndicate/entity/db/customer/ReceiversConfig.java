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

package team.syndicate.entity.db.customer;

public class ReceiversConfig {

    private String consultingAddress;
    private String supportL15Address;
    private String supportL2Address;
    private String supportHybridL2Address;
    private String supportL3Address;
    private String securityAddress;
    private String securityInfrastructureAddress;
    private String supportAutoEspAddress;
    private String wftVulnerabilityManagementAddress;

    public String getConsultingAddress() {
        return consultingAddress;
    }

    public String getSupportL15Address() {
        return supportL15Address;
    }

    public String getSupportL2Address() {
        return supportL2Address;
    }

    public String getSupportHybridL2Address() {
        return supportHybridL2Address;
    }

    public String getSupportL3Address() {
        return supportL3Address;
    }

    public String getSecurityAddress() {
        return securityAddress;
    }

    public String getSecurityInfrastructureAddress() {
        return securityInfrastructureAddress;
    }

    public String getSupportAutoEspAddress() {
        return supportAutoEspAddress;
    }

    public String getWftVulnerabilityManagementAddress() {
        return wftVulnerabilityManagementAddress;
    }
}
