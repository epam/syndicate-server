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

import com.fasterxml.jackson.annotation.JsonAlias;

import java.util.Map;

public class AdminAddApplicationCommand {

    @JsonAlias("customer_id")
    private String customerId;
    private String type;
    private Map<String, Object> meta;
    private String description;
    private String secret; // todo introduce annotation for sensitive data fields
    private String secretPlaceholder;
    private boolean force;

    public String getCustomerId() {
        return customerId;
    }

    public String getType() {
        return type;
    }

    public Map<String, Object> getMeta() {
        return meta;
    }

    public String getDescription() {
        return description;
    }

    public String getSecret() {
        return secret;
    }

    public String getSecretPlaceholder() {
        return secretPlaceholder;
    }

    public boolean isForce() {
        return force;
    }
}
