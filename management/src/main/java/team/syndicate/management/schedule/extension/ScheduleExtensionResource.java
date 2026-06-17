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

package team.syndicate.management.schedule.extension;

import io.maestro3.schedule.engine.model.resource.IScheduleResource;
import io.maestro3.schedule.engine.model.resource.ScheduleResourceTag;
import team.syndicate.entity.db.extension.SyndicateExtension;

import java.util.Collection;
import java.util.Collections;

public record ScheduleExtensionResource(SyndicateExtension extension,
                                        String resourceType,
                                        String resourceId) implements IScheduleResource {
    @Override
    public String getTenantName() {
        return extension.getName();
    }

    @Override
    public String getRegionName() {
        return extension.getName();
    }

    @Override
    public String getResourceId() {
        return resourceId;
    }

    @Override
    public String getResourceOwner() {
        return null;
    }

    @Override
    public Collection<ScheduleResourceTag> getResourceTags() {
        return Collections.emptyList();
    }
}
