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

package team.syndicate.core.service.impl;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.service.ILocalTeamsTemplateRenderingEngine;
import team.syndicate.integration.component.msteams.MsTeamsIncomingWebhookMessageSender;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author Serhii Akhmetshin
 * Created: 04/07/2024
 */
@Service
public class LocalTeamsTemplateRenderingEngine implements ILocalTeamsTemplateRenderingEngine {
    @Autowired
    private MsTeamsIncomingWebhookMessageSender sender;

    private final Cache<String, String> templateCache = CacheBuilder.newBuilder()
            .expireAfterWrite(1, TimeUnit.HOURS)
            .build();

    @Override
    public String renderTemplate(String messageType, Map<String, Object> params) {
        return sender.renderMessage(messageType, params);
    }

    @Override
    public String loadTemplate(String templateFileName) {
        String cached = templateCache.getIfPresent(templateFileName);
        if (cached != null) {
            return cached;
        }
        String template = sender.findTemplate(templateFileName);
        if (template != null) {
            templateCache.put(templateFileName, template);
        }
        return template;
    }
}
