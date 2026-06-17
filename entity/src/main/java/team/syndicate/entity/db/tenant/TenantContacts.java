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

package team.syndicate.entity.db.tenant;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.ArrayList;
import java.util.List;

public class TenantContacts {

    @JsonProperty(Fields.PRIMARY_CONTACTS)
    @Field(Fields.PRIMARY_CONTACTS)
    private List<String> primaryContacts = new ArrayList<>();
    @JsonProperty(Fields.SECONDARY_CONTACTS)
    @Field(Fields.SECONDARY_CONTACTS)
    private List<String> secondaryContacts = new ArrayList<>();
    @JsonProperty(Fields.TENANT_MANAGER_CONTACTS)
    @Field(Fields.TENANT_MANAGER_CONTACTS)
    private List<String> tenantManagerContacts = new ArrayList<>();
    @JsonProperty(Fields.DEFAULT_RESOURCE_OWNER_CONTACT)
    @Field(Fields.DEFAULT_RESOURCE_OWNER_CONTACT)
    private String defaultResourceOwnerContact;

    public List<String> getPrimaryContacts() {
        return primaryContacts;
    }

    public List<String> getSecondaryContacts() {
        return secondaryContacts;
    }

    public List<String> getTenantManagerContacts() {
        return tenantManagerContacts;
    }

    public String getDefaultResourceOwnerContact() {
        return defaultResourceOwnerContact;
    }

    private static class Fields {
        private static final String PRIMARY_CONTACTS = "pc";
        private static final String SECONDARY_CONTACTS = "sc";
        private static final String TENANT_MANAGER_CONTACTS = "tmc";
        private static final String DEFAULT_RESOURCE_OWNER_CONTACT = "do";
    }
}
