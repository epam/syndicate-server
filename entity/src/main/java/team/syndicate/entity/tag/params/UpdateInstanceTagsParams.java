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

package team.syndicate.entity.tag.params;

import java.util.Map;

public record UpdateInstanceTagsParams(String cloud, String tenantDisplayName, String regionName, String instanceId,
                                       Map<String, String> newTags, boolean overwrite)
        implements IInstanceTagsParams {

    @Override
    public String getCloud() {
        return cloud;
    }

    @Override
    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    @Override
    public String getRegionName() {
        return regionName;
    }

    @Override
    public String getInstanceId() {
        return instanceId;
    }
}
