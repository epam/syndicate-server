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

import team.syndicate.entity.db.image.OsType;

public class AdminAddImageCommand {

    private String imageId;
    private String description;
    private OsType osType;
    private String region;
    private boolean allRegions;
    private boolean rewrite;

    public String getImageId() {
        return imageId;
    }

    public String getDescription() {
        return description;
    }

    public OsType getOsType() {
        return osType;
    }

    public String getRegion() {
        return region;
    }

    public boolean isAllRegions() {
        return allRegions;
    }

    public boolean isRewrite() {
        return rewrite;
    }
}
