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

package team.syndicate.entity.ssh_key;

public class SshKeyDto {

    private String cloud;
    private String tenant;
    private String region;
    private String name;
    private String status;
    private String publicPart;
    private String privateKey;
    private String owner;

    public String getCloud() {
        return cloud;
    }

    public SshKeyDto withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public String getTenant() {
        return tenant;
    }

    public SshKeyDto withTenant(String tenant) {
        this.tenant = tenant;
        return this;
    }

    public String getRegion() {
        return region;
    }

    public SshKeyDto withRegion(String region) {
        this.region = region;
        return this;
    }

    public String getName() {
        return name;
    }

    public SshKeyDto withName(String name) {
        this.name = name;
        return this;
    }

    public String getStatus() {
        return status;
    }

    public SshKeyDto withStatus(String status) {
        this.status = status;
        return this;
    }

    public String getPublicPart() {
        return publicPart;
    }

    public SshKeyDto withPublicPart(String publicPart) {
        this.publicPart = publicPart;
        return this;
    }

    public String getPrivateKey() {
        return privateKey;
    }

    public SshKeyDto withPrivateKey(String privateKey) {
        this.privateKey = privateKey;
        return this;
    }

    public String getOwner() {
        return owner;
    }

    public SshKeyDto withOwner(String owner) {
        this.owner = owner;
        return this;
    }
}
