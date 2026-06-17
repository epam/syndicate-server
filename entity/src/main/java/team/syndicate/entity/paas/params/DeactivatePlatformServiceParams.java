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

public class DeactivatePlatformServiceParams {
    
    private Region region;
    private Tenant tenant;
    private String serviceEntryId;
    private String requester;

    public Region getRegion() {
        return region;
    }

    public DeactivatePlatformServiceParams withRegion(Region region) {
        this.region = region;
        return this;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public DeactivatePlatformServiceParams withTenant(Tenant tenant) {
        this.tenant = tenant;
        return this;
    }

    public String getServiceEntryId() {
        return serviceEntryId;
    }

    public DeactivatePlatformServiceParams withServiceEntryId(String serviceEntryId) {
        this.serviceEntryId = serviceEntryId;
        return this;
    }

    public String getRequester() {
        return requester;
    }

    public DeactivatePlatformServiceParams withRequester(String requester) {
        this.requester = requester;
        return this;
    }
}
