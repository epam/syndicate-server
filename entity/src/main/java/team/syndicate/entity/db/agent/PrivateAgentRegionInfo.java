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

package team.syndicate.entity.db.agent;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

public class PrivateAgentRegionInfo {

    @Field(Fields.REGION_NAME)
    @JsonProperty(Fields.REGION_NAME)
    private String regionName;
    @Field(Fields.RELATED_TENANTS)
    @JsonProperty(Fields.RELATED_TENANTS)
    private List<PrivateAgentTenantInfo> relatedTenants;

    public String getRegionName() {
        return regionName;
    }

    public List<PrivateAgentTenantInfo> getRelatedTenants() {
        return relatedTenants;
    }

    public static final class Fields {
        public static final String REGION_NAME = "regionName";
        public static final String RELATED_TENANTS = "relatedTenants";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}