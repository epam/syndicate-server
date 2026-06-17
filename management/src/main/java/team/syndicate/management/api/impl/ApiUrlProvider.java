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

package team.syndicate.management.api.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.management.constant.ApiConstants;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.terraform.engine.management.interfaces.webhook.IApiUrlProvider;
import team.syndicate.terraform.engine.terraform.integration.model.ITerraformTemplateInfo;

import java.util.Optional;

@Service
public class ApiUrlProvider implements IApiUrlProvider {

    private static final String CALLBACK_URL_PATTERN = "%s%s%s?%s=%s";

    private final ISettingService settingService;
    private final String apiUrlPrefix;
    private final String webhookControllerSuffix;

    @Autowired
    public ApiUrlProvider(ISettingService settingService,
                          @Value("${server.servlet.context-path}") String apiUrlPrefix,
                          @Value("${terraform.webhook.controller.suffix}") String webhookControllerSuffix) {
        this.settingService = settingService;
        this.apiUrlPrefix = apiUrlPrefix;
        this.webhookControllerSuffix = webhookControllerSuffix;
    }

    @Override
    public String generateWebhookCallbackUrl(final ITerraformTemplateInfo terraformTemplate) {
        Optional<String> apiHost = settingService.getValue(SettingConstants.API_HOST_SETTING);
        return apiHost.map(host -> String.format(CALLBACK_URL_PATTERN, host, apiUrlPrefix, webhookControllerSuffix,
                        ApiConstants.TEMPLATE_ID, terraformTemplate.getTemplateId()))
                .orElseThrow(() -> new IllegalStateException("API host setting not found"));
    }
}
