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

package team.syndicate.integration.configuration;

import io.maestro3.sdk.internal.provider.IM3CredentialsProvider;
import io.maestro3.sdk.internal.signer.IM3Signer;
import io.maestro3.sdk.internal.signer.impl.M3Signer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = {
        "team.syndicate.integration.component.controller",
        "team.syndicate.integration.component.msteams",
        "team.syndicate.integration.processor",
        "team.syndicate.integration.security"
})
public class ApiComponentConfiguration {

    @Bean
    IM3Signer signer(IM3CredentialsProvider credentialsProvider) {
        return new M3Signer(credentialsProvider);
    }
}
