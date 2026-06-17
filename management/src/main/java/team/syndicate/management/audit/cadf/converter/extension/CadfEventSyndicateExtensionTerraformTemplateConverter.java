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

package team.syndicate.management.audit.cadf.converter.extension;

import com.fasterxml.jackson.core.type.TypeReference;
import io.maestro3.cadf.converter.ICadfConverter;
import io.maestro3.cadf.model.CadfAuditEvent;
import org.springframework.stereotype.Component;
import team.syndicate.entity.cadf.extension.CadfExtensionTerraformTemplateData;
import team.syndicate.entity.db.terraform.TerraformTemplateDbUpdateParameters;
import team.syndicate.management.audit.cadf.converter.AbstractCadfConverter;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageInfo;
import team.syndicate.utils.JsonUtils;

import java.util.Map;
import java.util.Optional;

@Component
public class CadfEventSyndicateExtensionTerraformTemplateConverter extends AbstractCadfConverter
        implements ICadfConverter<CadfExtensionTerraformTemplateData> {

    @Override
    public CadfAuditEvent convert(CadfExtensionTerraformTemplateData cadfExtensionTerraformTemplateData) {
        throw new UnsupportedOperationException();
    }

    @Override
    public CadfExtensionTerraformTemplateData unconvert(final CadfAuditEvent cadfAuditEvent) {
        final String updateParametersJson = extractAttachmentContent(cadfAuditEvent, "updateParameters");
        final TerraformTemplateDbUpdateParameters updateParameters = JsonUtils.parseJson(updateParametersJson, TerraformTemplateDbUpdateParameters.class);
        final String metadataJson = extractAttachmentContent(cadfAuditEvent, "metadata");
        final Map<String, Object> metadata = JsonUtils.parseJson(metadataJson, new TypeReference<>() {});
        final Boolean multiStack = extractAttachmentContent(cadfAuditEvent, "multiStack");
        final Boolean system = extractAttachmentContent(cadfAuditEvent, "system");
        final String storageInfoJson = extractAttachmentContent(cadfAuditEvent, "storageInfo");
        final TerraformTemplateStorageInfo storageInfo = JsonUtils.parseJson(storageInfoJson, TerraformTemplateStorageInfo.class);
        return new CadfExtensionTerraformTemplateData()
                .withTemplateId(extractAttachmentContent(cadfAuditEvent, "templateId"))
                .withUpdateParameters(updateParameters)
                .withTaskId(extractAttachmentContent(cadfAuditEvent, "taskId"))
                .withTenantName(extractAttachmentContent(cadfAuditEvent, "tenantName"))
                .withCloud(extractAttachmentContent(cadfAuditEvent, "cloud"))
                .withTemplateName(extractAttachmentContent(cadfAuditEvent, "templateName"))
                .withTemplateDescription(extractAttachmentContent(cadfAuditEvent, "templateDescription"))
                .withMultiStack(Optional.ofNullable(multiStack).orElse(false))
                .withSystem(Optional.ofNullable(system).orElse(false))
                .withStorageInfo(storageInfo)
                .withMetadata(metadata);
    }
}
