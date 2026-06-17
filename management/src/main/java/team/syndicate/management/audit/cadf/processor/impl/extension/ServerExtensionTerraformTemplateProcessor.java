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

package team.syndicate.management.audit.cadf.processor.impl.extension;

import io.maestro3.cadf.converter.ICadfConverter;
import io.maestro3.cadf.model.CadfAuditEvent;
import io.maestro3.cadf.model.CadfResourceTypes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.cadf.extension.CadfExtensionTerraformTemplateData;
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.entity.terraform.TerraformTemplateInfoWrapper;
import team.syndicate.management.audit.cadf.processor.ICadfEventProcessor;
import team.syndicate.management.service.ITerraformTemplateService;
import team.syndicate.terraform.engine.management.model.CreateOrUpdateTerraformTemplateParams;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManager;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManagerProvider;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageType;

import java.util.Map;
import java.util.Optional;

@Component
public class ServerExtensionTerraformTemplateProcessor implements ICadfEventProcessor {

    private static final Logger LOG = LoggerFactory.getLogger(ServerExtensionTerraformTemplateProcessor.class);

    private final ICadfConverter<CadfExtensionTerraformTemplateData> cadfConverter;
    private final ITerraformTemplateService terraformTemplateService;
    private final ITerraformTemplateStorageManagerProvider storageManagerProvider;

    @Autowired
    public ServerExtensionTerraformTemplateProcessor(ICadfConverter<CadfExtensionTerraformTemplateData> cadfConverter,
                                                     ITerraformTemplateService terraformTemplateService,
                                                     ITerraformTemplateStorageManagerProvider storageManagerProvider) {
        this.cadfConverter = cadfConverter;
        this.terraformTemplateService = terraformTemplateService;
        this.storageManagerProvider = storageManagerProvider;
    }

    @Override
    public String getEventGroup() {
        return CadfResourceTypes.privateAgent().getRelativeUri();
    }

    @Override
    public String getTargetType() {
        return "server_extension_terraform_template";
    }

    @Override
    public void processEvent(final CadfAuditEvent cadfEvent) {
        final CadfExtensionTerraformTemplateData data = cadfConverter.unconvert(cadfEvent);
        final String action = cadfEvent.getAction();
        switch (action) {
            case "create_system" -> createTemplate(data);
            case "update" -> terraformTemplateService.updateTemplate(data.getTemplateId(), data.getUpdateParameters());
            case "remove_task" -> terraformTemplateService.removeTask(data.getTemplateId(), data.getTaskId());
            case "delete_system" -> deleteTemplate(data);
            case null, default -> LOG.error("Unsupported extension terraform template action: {}", action);
        }
    }

    private void createTemplate(final CadfExtensionTerraformTemplateData data) {
        final TerraformTemplateStorageInfo storageInfo = data.getStorageInfo();
        final TerraformTemplateStorageType storageType = storageInfo.getStorageType();
        final ITerraformTemplateStorageManager storageManager = storageManagerProvider.provideStorageManager(storageType);
        final Optional<TerraformTemplate> templateFromDb = terraformTemplateService.findSystemTemplateByName(data.getTemplateName());
        final CreateOrUpdateTerraformTemplateParams.Builder paramsBuilder = CreateOrUpdateTerraformTemplateParams.builder()
                .withTemplateName(data.getTemplateName())
                .withDescription(data.getTemplateDescription())
                .withMultiStack(data.isMultiStack())
                .withSystemTemplate(data.isSystem())
                .withMetadata(data.getMetadata());

        final CreateOrUpdateTerraformTemplateParams params = populateWithStorageInfo(paramsBuilder, storageInfo);
        if (templateFromDb.isEmpty()) {
            storageManager.createSystemTemplate(data.getCloud(), params);
        } else {
            storageManager.updateSystemTemplate(new TerraformTemplateInfoWrapper(templateFromDb.get()), params);
        }
    }

    private CreateOrUpdateTerraformTemplateParams populateWithStorageInfo(final CreateOrUpdateTerraformTemplateParams.Builder paramsBuilder,
                                                                          final TerraformTemplateStorageInfo storageInfo) {
        final TerraformTemplateStorageType storageType = storageInfo.getStorageType();
        if (storageType == TerraformTemplateStorageType.S3) {
            final Map<String, String> storageParams = storageInfo.getStorageParams();
            return paramsBuilder.withS3Storage()
                    .withBucketName(storageParams.get(TerraformTemplateStorageInfo.Fields.BUCKET_NAME))
                    .withPrefix(storageParams.get(TerraformTemplateStorageInfo.Fields.PREFIX))
                    .withParentId(storageParams.get(TerraformTemplateStorageInfo.Fields.PARENT_ID))
                    .withRegion(storageParams.get(TerraformTemplateStorageInfo.Fields.REGION))
                    .withCreateCopy(Boolean.parseBoolean(storageParams.get(TerraformTemplateStorageInfo.Fields.CREATE_COPY)))
                    .build();
        } else if (storageType == TerraformTemplateStorageType.INTERNAL_STORAGE) {
            return paramsBuilder.withInternalStorage()
                    .withPreUploaded(true)
                    .build();
        }
        throw new UnsupportedOperationException("Unsupported terraform storage type: " + storageType);
    }

    private void deleteTemplate(final CadfExtensionTerraformTemplateData data) {
        final Optional<TerraformTemplate> templateFromDb = terraformTemplateService.findSystemTemplateByName(data.getTemplateName());
        if (templateFromDb.isEmpty()) {
            LOG.error("System terraform template with name {} not found, cannot delete", data.getTemplateName());
            return;
        }

        final TerraformTemplate template = templateFromDb.get();
        final TerraformTemplateStorageInfo storageInfo = template.getStorageInfo();
        final TerraformTemplateStorageType storageType = storageInfo.getStorageType();
        final ITerraformTemplateStorageManager storageManager = storageManagerProvider.provideStorageManager(storageType);
        storageManager.forceDeleteTemplate(new TerraformTemplateInfoWrapper(template));
    }
}
