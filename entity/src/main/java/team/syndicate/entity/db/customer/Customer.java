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

package team.syndicate.entity.db.customer;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Document("Customers")
public class Customer implements DbEntity {

    @Field(Fields.NAME)
    @JsonProperty(Fields.NAME)
    private String name;
    @Field(Fields.DISPLAY_NAME)
    @JsonProperty(Fields.DISPLAY_NAME)
    private String displayName;
    @Field(Fields.DOMAIN)
    @JsonProperty(Fields.DOMAIN)
    private String domain;
    @Field(Fields.AD_NAME)
    @JsonProperty(Fields.AD_NAME)
    private String adName;
    @Field(Fields.TYPE)
    @JsonProperty(Fields.TYPE)
    private String type;
    @Field(Fields.CUSTOMER_ADMINS)
    @JsonProperty(Fields.CUSTOMER_ADMINS)
    private List<String> customerAdmins = new ArrayList<>();
    @Field(Fields.ACCESS_KEY)
    @JsonProperty(Fields.ACCESS_KEY)
    private String accessKey;
    @Field(Fields.SECURITY_GROUPS)
    @JsonProperty(Fields.SECURITY_GROUPS)
    private List<CustomerSecurityGroup> securityGroups = new ArrayList<>();
    @Field(Fields.CONFIG)
    @JsonProperty(Fields.CONFIG)
    private CustomerConfig config;
    @Field(Fields.RECEIVERS_CONFIG)
    @JsonProperty(Fields.RECEIVERS_CONFIG)
    private ReceiversConfig receiversConfig;
    @Field(Fields.SOURCE_DATA_TENANTS)
    @JsonProperty(Fields.SOURCE_DATA_TENANTS)
    private Map<String, String> sourceDataTenants = new HashMap<>();
    @Field(Fields.MAIL_CONFIG)
    @JsonProperty(Fields.MAIL_CONFIG)
    private CustomerMailConfig mailConfig;
    @Field(Fields.AVAILABLE_FEATURES)
    @JsonProperty(Fields.AVAILABLE_FEATURES)
    private List<String> availableFeatures;
    @Field(Fields.LANGUAGE)
    @JsonProperty(Fields.LANGUAGE)
    private String language;
    @Field(Fields.LOGO_MOBILE)
    @JsonProperty(Fields.LOGO_MOBILE)
    private Map<String, String> logoMobile = new HashMap<>();
    @Field(Fields.LOGO_DESKTOP)
    @JsonProperty(Fields.LOGO_DESKTOP)
    private Map<String, String> logoDesktop = new HashMap<>();
    @Field(Fields.ACTIVE)
    @JsonProperty(Fields.ACTIVE)
    private boolean active;

    public String getName() {
        return name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDomain() {
        return domain;
    }

    public String getAdName() {
        return adName;
    }

    public String getType() {
        return type;
    }

    public List<String> getCustomerAdmins() {
        return customerAdmins;
    }

    public String getAccessKey() {
        return accessKey;
    }

    public List<CustomerSecurityGroup> getSecurityGroups() {
        return securityGroups;
    }

    public CustomerConfig getConfig() {
        return config;
    }

    public ReceiversConfig getReceiversConfig() {
        return receiversConfig;
    }

    public Map<String, String> getSourceDataTenants() {
        return sourceDataTenants;
    }

    public CustomerMailConfig getMailConfig() {
        return mailConfig;
    }

    public List<String> getAvailableFeatures() {
        return availableFeatures;
    }

    public String getLanguage() {
        return language;
    }

    public Map<String, String> getLogoMobile() {
        return logoMobile;
    }

    public Map<String, String> getLogoDesktop() {
        return logoDesktop;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public String toString() {
        return "Customer{" +
                "name='" + name + '\'' +
                ", displayName='" + displayName + '\'' +
                ", domain='" + domain + '\'' +
                ", adName='" + adName + '\'' +
                ", type='" + type + '\'' +
                ", customerAdmins=" + customerAdmins +
                ", accessKey='" + accessKey + '\'' +
                ", securityGroups=" + securityGroups +
                ", config=" + config +
                ", receiversConfig=" + receiversConfig +
                ", sourceDataTenants=" + sourceDataTenants +
                ", mailConfig=" + mailConfig +
                ", availableFeatures=" + availableFeatures +
                ", language='" + language + '\'' +
                ", logoMobile=" + logoMobile +
                ", logoDesktop=" + logoDesktop +
                ", active=" + active +
                '}';
    }

    public static final class Fields {
        public static final String NAME = "n";
        public static final String DISPLAY_NAME = "dn";
        public static final String DOMAIN = "d";
        public static final String AD_NAME = "adn";
        public static final String TYPE = "t";
        public static final String CUSTOMER_ADMINS = "ca";
        public static final String ACCESS_KEY = "ac";
        public static final String SECURITY_GROUPS = "sg";
        public static final String CONFIG = "cfg";
        public static final String RECEIVERS_CONFIG = "rc";
        public static final String SOURCE_DATA_TENANTS = "sdt";
        public static final String MAIL_CONFIG = "mc";
        public static final String AVAILABLE_FEATURES = "af";
        public static final String LANGUAGE = "lang";
        public static final String LOGO_MOBILE = "lom";
        public static final String LOGO_DESKTOP = "lod";
        public static final String ACTIVE = "act";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}