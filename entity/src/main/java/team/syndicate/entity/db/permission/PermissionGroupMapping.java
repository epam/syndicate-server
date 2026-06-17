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

package team.syndicate.entity.db.permission;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;

import java.util.Set;

@Document(collection = "PermissionGroupMappings")
public class PermissionGroupMapping implements DbEntity {

    @Field(Fields.ID)
    @JsonProperty(Fields.ID)
    private String id;
    @Field(Fields.PERMISSION_GROUPS)
    @JsonProperty(Fields.PERMISSION_GROUPS)
    private Set<String> permissionGroups;
    @Field(Fields.USER)
    @JsonProperty(Fields.USER)
    private String user;

    public String getId() {
        return id;
    }

    public Set<String> getPermissionGroups() {
        return permissionGroups;
    }

    public String getUser() {
        return user;
    }

    public static final class Fields {

        public static final String ID = "id";
        public static final String PERMISSION_GROUPS = "permissionGroups";
        public static final String USER = "user";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }

}
