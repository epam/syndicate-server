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
import team.syndicate.entity.cadf.extension.CadfExtensionTerraformStackData;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.entity.terraform.TerraformTemplateDto;
import team.syndicate.entity.terraform.TerraformTemplateInfoWrapper;
import team.syndicate.management.audit.cadf.processor.ICadfEventProcessor;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.service.ITerraformStackService;
import team.syndicate.management.service.ITerraformTemplateService;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManager;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManagerProvider;
import team.syndicate.terraform.engine.terraform.integration.IContextExtension;
import team.syndicate.terraform.engine.terraform.integration.MetadataContextExtension;
import team.syndicate.terraform.engine.terraform.integration.model.TemplateStatus;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageType;
import team.syndicate.utils.CollectionUtils;

import java.util.Objects;
import java.util.Optional;

@Component
public class ServerExtensionTerraformStackProcessor implements ICadfEventProcessor {

    private static final Logger LOG = LoggerFactory.getLogger(ServerExtensionTerraformStackProcessor.class);

    private final ICadfConverter<CadfExtensionTerraformStackData> cadfConverter;
    private final ITerraformStackService terraformStackService;
    private final ITerraformTemplateService terraformTemplateService;
    private final ITerraformTemplateStorageManagerProvider storageManagerProvider;
    private final ITenantService tenantService;

    @Autowired
    public ServerExtensionTerraformStackProcessor(ICadfConverter<CadfExtensionTerraformStackData> cadfConverter,
                                                  ITerraformStackService terraformStackService,
                                                  ITerraformTemplateService terraformTemplateService,
                                                  ITerraformTemplateStorageManagerProvider storageManagerProvider,
                                                  ITenantService tenantService) {
        this.cadfConverter = cadfConverter;
        this.terraformStackService = terraformStackService;
        this.terraformTemplateService = terraformTemplateService;
        this.storageManagerProvider = storageManagerProvider;
        this.tenantService = tenantService;
    }

    @Override
    public String getEventGroup() {
        return CadfResourceTypes.privateAgent().getRelativeUri();
    }

    @Override
    public String getTargetType() {
        return "server_extension_terraform_stack";
    }

    @Override
    public void processEvent(final CadfAuditEvent cadfEvent) {
        final CadfExtensionTerraformStackData data = cadfConverter.unconvert(cadfEvent);
        final String action = cadfEvent.getAction();
        switch (action) {
            case "apply_system" -> applySystemTemplate(data);
            case "update_providers" ->
                    terraformStackService.updateStackProviders(data.getStackId(), data.getProviders());
            case "update_sub_directory" ->
                    terraformStackService.updateStackSubDirectory(data.getStackId(), data.getSubDirectory());
            case "create" -> createStack(data);
            case "update_status" -> terraformStackService.updateStackStatus(data.getStackId(), data.getStatus(),
                    data.getErrorMessage(), Optional.ofNullable(data.getModificationTimestamp()).orElse(0L));
            case "update_variables" ->
                    terraformStackService.updateStackVariables(data.getStackId(), data.getVariables());
            case "update_output" -> terraformStackService.updateStackOutput(data.getStackId(), data.getOutput());
            case "update_metadata" -> terraformStackService.updateStackMetadata(data.getStackId(), data.getMetadata());
            case null, default -> LOG.error("Unsupported extension terraform stack action: {}", action);
        }
    }

    private void createStack(final CadfExtensionTerraformStackData data) {
        final TerraformTemplateDto dto = TerraformTemplateDto.builder()
                .withCloud(data.getCloud())
                .withTenantName(data.getTenantName())
                .withTemplateId(data.getTemplateId())
                .withName(data.getTemplateName())
                .withTemplateStatus(TemplateStatus.PENDING_PLANNING)
                .withDescription(data.getDescription())
                .withOwner(data.getOwner())
                .withProviders(data.getProviders())
                .withStorageInfo(data.getStorageInfo())
                .withMetadata(data.getMetadata())
                .build();
        terraformStackService.createStack(dto);
    }

    private void applySystemTemplate(final CadfExtensionTerraformStackData data) {

        final Optional<TerraformTemplate> templateFromDb = terraformTemplateService.findSystemTemplateByName(data.getTemplateName());
        if (templateFromDb.isEmpty()) {
            LOG.error("System terraform template with name '{}' was not found, cannot apply it", data.getTemplateName());
            return;
        }

        final TerraformTemplate template = templateFromDb.get();
        final Tenant tenant = tenantService.findByName(data.getTenantName())
                .orElseThrow();// todo
        if (!Objects.equals(tenant.getCloud(), template.getCloud())) {
            LOG.error("Cloud mismatch between tenant and terraform template, cannot apply template. Tenant cloud: {}, template cloud: {}",
                    tenant.getCloud(), template.getCloud());
            return;
        }

        final TerraformTemplateStorageInfo storageInfo = template.getStorageInfo();
        final TerraformTemplateStorageType storageType = storageInfo.getStorageType();
        final ITerraformTemplateStorageManager storageManager = storageManagerProvider.provideStorageManager(storageType);
        final IContextExtension contextExtension;
        if (CollectionUtils.isNotEmpty(data.getMetadata())) {
            contextExtension = new MetadataContextExtension()
                    .withTenantName(tenant.getName())
                    .withMetadata(data.getMetadata());
        } else {
            contextExtension = null;
        }
        storageManager.applyTemplate(tenant, new TerraformTemplateInfoWrapper(template), data.getStackId(), "SYSTEM",
                data.getVariables(), contextExtension);
    }
}
