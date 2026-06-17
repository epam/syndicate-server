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

import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;

public class ListPlatformServiceEntriesParams {
    
    private Region region;
    private Tenant tenant;
    private String owner;
    private String serviceEntryId;
    private String serviceName;

    public Region getRegion() {
        return region;
    }

    public ListPlatformServiceEntriesParams withRegion(Region region) {
        this.region = region;
        return this;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public ListPlatformServiceEntriesParams withTenant(Tenant tenant) {
        this.tenant = tenant;
        return this;
    }

    public String getOwner() {
        return owner;
    }

    public ListPlatformServiceEntriesParams withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public String getServiceEntryId() {
        return serviceEntryId;
    }

    public ListPlatformServiceEntriesParams withServiceEntryId(String serviceEntryId) {
        this.serviceEntryId = serviceEntryId;
        return this;
    }

    public String getServiceName() {
        return serviceName;
    }

    public ListPlatformServiceEntriesParams withServiceName(String serviceName) {
        this.serviceName = serviceName;
        return this;
    }
}
