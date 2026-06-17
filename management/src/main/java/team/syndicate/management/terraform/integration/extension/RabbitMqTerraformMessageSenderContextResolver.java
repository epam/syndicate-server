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

package team.syndicate.management.terraform.integration.extension;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.extension.SyndicateExtension;
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.management.service.ISyndicateExtensionService;
import team.syndicate.terraform.engine.management.interfaces.model.RabbitMqTerraformMessageSenderContext;
import team.syndicate.terraform.engine.management.rabbit.IRabbitMqTerraformMessageSenderContextResolver;
import team.syndicate.utils.CollectionUtils;

import java.util.Map;
import java.util.Optional;

@Component
public class RabbitMqTerraformMessageSenderContextResolver implements IRabbitMqTerraformMessageSenderContextResolver {

    private static final Logger LOG = LoggerFactory.getLogger(RabbitMqTerraformMessageSenderContextResolver.class);

    private final ISyndicateExtensionService extensionService;

    @Autowired
    public RabbitMqTerraformMessageSenderContextResolver(ISyndicateExtensionService extensionService) {
        this.extensionService = extensionService;
    }

    @Override
    public Optional<RabbitMqTerraformMessageSenderContext> resolve(final Map<String, Object> metadata) {
        if (CollectionUtils.isEmpty(metadata)) {
            return Optional.empty();
        }

        final Object extensionNameObj = metadata.get(TerraformTemplate.Fields.METADATA_EXTENSION_NAME);
        if (extensionNameObj == null) {
            return Optional.empty();
        }

        if (extensionNameObj instanceof String extensionName) {
            return resolveForExtension(extensionName);
        } else {
            LOG.error("Malformed extension name provided in metadata");
            return Optional.empty();
        }
    }

    private Optional<RabbitMqTerraformMessageSenderContext> resolveForExtension(final String extensionName) {
        final Optional<SyndicateExtension> extension = extensionService.findById(extensionName);
        if (extension.isEmpty()) {
            LOG.error("Specified syndicate extension not found: {}", extension);
            return Optional.empty();
        }

        return extension.map(SyndicateExtension::getTerraformSenderConfig)
                .map(senderConfig -> new RabbitMqTerraformMessageSenderContext(senderConfig.exchangeName(), senderConfig.queueName()));
    }
}
