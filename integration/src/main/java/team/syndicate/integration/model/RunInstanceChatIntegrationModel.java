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

package team.syndicate.integration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/**
 * @author Serhii Akhmetshin
 * Created: 08/07/2024
 */
public class RunInstanceChatIntegrationModel {
    @JsonProperty(
            required = true
    )
    @JsonPropertyDescription("Tenant display name were new virtual machine will be started")
    private String tenantName;
    @JsonProperty(
            required = true
    )
    @JsonPropertyDescription("Region name were new virtual machine will be started")
    private String region;
    @JsonProperty(
            required = true
    )
    @JsonPropertyDescription("Instance name that will be used for new virtual machine")
    private String instanceName;
    @JsonProperty(
            required = true
    )
    @JsonPropertyDescription("Image name that will be used as source for virtual machine")
    private String imageId;
    @JsonProperty(
            required = true
    )
    @JsonPropertyDescription("Virtual machine size. Represent count of vCpu, RAM and storage")
    private String shape;
    @JsonProperty(
            required = true
    )
    @JsonPropertyDescription("Email of the request initiator")
    private String owner;
    @JsonProperty(
            required = true
    )
    @JsonPropertyDescription("Name of user ssh key")
    private String keyName;

    public RunInstanceChatIntegrationModel(String tenantName, String region, String instanceName,
                                           String imageId, String shape, String owner, String keyName) {
        this.tenantName = tenantName;
        this.region = region;
        this.instanceName = instanceName;
        this.imageId = imageId;
        this.shape = shape;
        this.owner = owner;
        this.keyName = keyName;
    }

    public RunInstanceChatIntegrationModel() {
    }

    public String getTenantName() {
        return tenantName;
    }

    public String getRegion() {
        return region;
    }

    public String getInstanceName() {
        return instanceName;
    }

    public String getImageId() {
        return imageId;
    }

    public String getShape() {
        return shape;
    }

    public String getOwner() {
        return owner;
    }

    public String getKeyName() {
        return keyName;
    }
}
