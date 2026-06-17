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

package team.syndicate.management.model;

import io.maestro3.sdk.M3Sdk;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public record RabbitMqConnectionContext(boolean sslEnabled, String virtualHost, String host, int port,
                                        String username, String password) {

    public String buildUri() {
        final String uriPattern = sslEnabled ? M3Sdk.M3SdkClientBuilder.RabbitExecutorBuilder.AMQPS_URI_PLACEHOLDER
                : M3Sdk.M3SdkClientBuilder.RabbitExecutorBuilder.AMQP_URI_PLACEHOLDER;
        return String.format(uriPattern,
                URLEncoder.encode(username, StandardCharsets.US_ASCII),
                URLEncoder.encode(password, StandardCharsets.US_ASCII),
                host, port);
    }
}
