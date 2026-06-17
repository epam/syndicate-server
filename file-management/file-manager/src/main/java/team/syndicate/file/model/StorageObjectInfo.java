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

package team.syndicate.file.model;

import java.util.Date;

public class StorageObjectInfo {

    private String key;
    private Date modifiedAt;

    public String getKey() {
        return key;
    }

    public StorageObjectInfo withKey(String key) {
        this.key = key;
        return this;
    }

    public Date getModifiedAt() {
        return modifiedAt;
    }

    public StorageObjectInfo withModifiedAt(Date modifiedAt) {
        this.modifiedAt = modifiedAt;
        return this;
    }
}
