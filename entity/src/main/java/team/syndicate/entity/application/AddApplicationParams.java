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

package team.syndicate.entity.application;

import com.fasterxml.jackson.annotation.JsonAlias;
import team.syndicate.entity.db.application.ApplicationType;

import java.util.Map;

public class AddApplicationParams {

    @JsonAlias("customer_id")
    private String customerId;
    private ApplicationType type;
    private Map<String, Object> meta;
    private String description;
    private String secret; // todo introduce annotation for sensitive data fields
    private String secretPlaceholder;
    private boolean force;

    public String getCustomerId() {
        return customerId;
    }

    public AddApplicationParams withCustomerId(String customerId) {
        this.customerId = customerId;
        return this;
    }

    public ApplicationType getType() {
        return type;
    }

    public AddApplicationParams withType(ApplicationType type) {
        this.type = type;
        return this;
    }

    public Map<String, Object> getMeta() {
        return meta;
    }

    public AddApplicationParams withMeta(Map<String, Object> meta) {
        this.meta = meta;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public AddApplicationParams withDescription(String description) {
        this.description = description;
        return this;
    }

    public String getSecret() {
        return secret;
    }

    public AddApplicationParams withSecret(String secret) {
        this.secret = secret;
        return this;
    }

    public String getSecretPlaceholder() {
        return secretPlaceholder;
    }

    public AddApplicationParams withSecretPlaceholder(String secretPlaceholder) {
        this.secretPlaceholder = secretPlaceholder;
        return this;
    }

    public boolean isForce() {
        return force;
    }

    public AddApplicationParams withForce(boolean force) {
        this.force = force;
        return this;
    }
}
