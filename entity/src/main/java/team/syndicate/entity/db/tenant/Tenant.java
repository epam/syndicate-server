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
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;
import team.syndicate.entity.db.region.Region;
import team.syndicate.terraform.engine.management.interfaces.model.ITenantInfo;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Document(collection = "Tenants")
public class Tenant implements DbEntity, ITenantInfo {

    @Field(Fields.TENANT_ID)
    @JsonProperty(Fields.TENANT_ID)
    private String tenantId;
    @Field(Fields.NAME)
    @JsonProperty(Fields.NAME)
    private String name;
    @Field(Fields.DISPLAY_NAME)
    @JsonProperty(Fields.DISPLAY_NAME)
    private String displayName;
    @Field(Fields.DISPLAY_NAME_LOWER_CASE)
    @JsonProperty(Fields.DISPLAY_NAME_LOWER_CASE)
    private String displayNameToLower;
    @Field(Fields.ACCOUNT_ID)
    @JsonProperty(Fields.ACCOUNT_ID)
    private String accountId;
    @Field(Fields.ACCOUNT_NUMBER)
    @JsonProperty(Fields.ACCOUNT_NUMBER)
    private String accountNumber;
    @Field(Fields.CONTACTS)
    @JsonProperty(Fields.CONTACTS)
    private TenantContacts contacts = new TenantContacts();
    @Field(Fields.REGIONS)
    @JsonProperty(Fields.REGIONS)
    private List<Region> regions = new ArrayList<>();
    @Field(Fields.READ_ONLY)
    @JsonProperty(Fields.READ_ONLY)
    private boolean readOnly;
    @Field(Fields.ACTIVE)
    @JsonProperty(Fields.ACTIVE)
    private boolean active;
    @Field(Fields.TENANT_STATE)
    @JsonProperty(Fields.TENANT_STATE)
    private TenantState tenantState;
    @Field(Fields.CUSTOMER_NAME)
    @JsonProperty(Fields.CUSTOMER_NAME)
    private String customerName;
    @Field(Fields.POSITIONS)
    @JsonProperty(Fields.POSITIONS)
    private List<PositionInTenant> positions = new ArrayList<>();
    @Field(Fields.TERRAFORM_PARAMS)
    @JsonProperty(Fields.TERRAFORM_PARAMS)
    private Map<String, String> terraformParams;
    @Field(Fields.CLOUD)
    @JsonProperty(Fields.CLOUD)
    private String cloud;
    //    @Field(Fields.ACTIVATION_DATE)
//    @JsonProperty(Fields.ACTIVATION_DATE)
//    private Date activationDate;
    @Field(Fields.DEACTIVATION_DATE)
    @JsonProperty(Fields.DEACTIVATION_DATE)
    private Date deactivationDate;
    @Field(Fields.PARENT_IDS)
    @JsonProperty(Fields.PARENT_IDS)
    private Map<String, String> parentIds = new HashMap<>();
    private boolean serviceTenant;
    @Field(Fields.EXTENSION_ID)
    @JsonProperty(Fields.EXTENSION_ID)
    private String extensionId;

    public Tenant() {
        this.tenantId = UUID.randomUUID().toString();
        this.active = true;
//        this.activationDate = new Date();
    }

    public String getTenantId() {
        return tenantId;
    }

    public String getName() {
        return name;
    }

    public Tenant withName(String name) {
        this.name = name;
        return this;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Tenant withDisplayName(String displayName) {
        this.displayName = displayName.toUpperCase();
        this.displayNameToLower = displayName.toLowerCase();
        return this;
    }

    public String getDisplayNameToLower() {
        return displayNameToLower;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public TenantContacts getContacts() {
        return contacts;
    }

    public List<Region> getRegions() {
        return regions;
    }

    public Set<String> getRegionNames() {
        return regions.stream()
                .map(Region::getName)
                .collect(Collectors.toSet());
    }

    public Tenant withRegion(List<Region> regions) {
        this.regions = Optional.ofNullable(regions).orElse(new ArrayList<>());
        return this;
    }

    public boolean isReadOnly() {
        return readOnly;
    }

    public boolean isActive() {
        return active;
    }

    public TenantState getTenantState() {
        return tenantState;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Tenant withCustomerName(String customerName) {
        this.customerName = customerName;
        return this;
    }

    public List<PositionInTenant> getPositions() {
        return positions;
    }

    public Map<String, String> getTerraformParams() {
        return terraformParams;
    }

    public String getCloud() {
        return cloud;
    }

    public Tenant withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

//    public Date getActivationDate() {
//        return activationDate;
//    }

    public Date getDeactivationDate() {
        return deactivationDate;
    }

    public Map<String, String> getParentIds() {
        return parentIds;
    }

    public boolean isServiceTenant() {
        return serviceTenant;
    }

    public String getExtensionId() {
        return extensionId;
    }

    public Tenant withExtensionId(String extensionId) {
        this.extensionId = extensionId;
        return this;
    }

    public Optional<Region> getTenantRegionById(String regionId) {
        return this.regions.stream()
                .filter(tenantRegion -> tenantRegion.getRegionId().equalsIgnoreCase(regionId))
                .findFirst();
    }

    public Optional<Region> getTenantRegionByName(String regionName) {
        return this.regions.stream()
                .filter(tenantRegion -> tenantRegion.getName().equalsIgnoreCase(regionName))
                .findFirst();
    }

    public static class Fields {
        public static final String TENANT_ID = "tid";
        public static final String NAME = "n";
        public static final String DISPLAY_NAME = "dn";
        public static final String DISPLAY_NAME_LOWER_CASE = "dntl";
        public static final String ACCOUNT_ID = "acc";
        public static final String ACCOUNT_NUMBER = "accN";
        public static final String CONTACTS = "ct";
        public static final String REGIONS = "r";
        public static final String READ_ONLY = "ro";
        public static final String ACTIVE = "act";
        public static final String TENANT_STATE = "ts";
        public static final String CUSTOMER_NAME = "ctmr";
        public static final String POSITIONS = "p";
        public static final String TERRAFORM_PARAMS = "ter";
        public static final String CLOUD = "c";
        public static final String ACTIVATION_DATE = "ad";
        public static final String DEACTIVATION_DATE = "dd";
        public static final String PARENT_IDS = "pid";
        public static final String EXTENSION_ID = "extensionId";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
