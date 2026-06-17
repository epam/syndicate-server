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
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;
import java.util.Objects;

public class CustomerSecurityGroup {

    @Field(Fields.NAME)
    @JsonProperty(Fields.NAME)
    private String name;
    @Field(Fields.DESCRIPTION)
    @JsonProperty(Fields.DESCRIPTION)
    private String description;
    @Field(Fields.IP_INFOS)
    @JsonProperty(Fields.IP_INFOS)
    private List<IpInfo> ipInfos;

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public List<IpInfo> getIpInfos() {
        return ipInfos;
    }

    @Override
    public String toString() {
        return "CustomerSecurityGroup{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", ipInfos=" + ipInfos +
                '}';
    }

    private static class Fields {
        private static final String NAME = "n";
        private static final String DESCRIPTION = "d";
        private static final String IP_INFOS = "ii";
    }

    public static class IpInfo {

        @Field(Fields.IP)
        @JsonProperty(Fields.IP)
        private String ip;
        @Field(Fields.DESCRIPTION)
        @JsonProperty(Fields.DESCRIPTION)
        private String description;

        public String getIp() {
            return ip;
        }

        public String getDescription() {
            return description;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) return true;
            if (object == null || getClass() != object.getClass()) return false;
            IpInfo ipInfo = (IpInfo) object;
            return Objects.equals(ip, ipInfo.ip);
        }

        @Override
        public int hashCode() {
            return Objects.hash(ip);
        }

        @Override
        public String toString() {
            return "IpInfo{" +
                    "ip='" + ip + '\'' +
                    ", description='" + description + '\'' +
                    '}';
        }

        private static class Fields {
            private static final String IP = "ip";
            private static final String DESCRIPTION = "d";
        }
    }
}
