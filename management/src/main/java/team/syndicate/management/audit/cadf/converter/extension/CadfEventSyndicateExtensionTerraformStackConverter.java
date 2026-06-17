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
import team.syndicate.entity.cadf.extension.CadfExtensionTerraformStackData;
import team.syndicate.management.audit.cadf.converter.AbstractCadfConverter;
import team.syndicate.terraform.engine.terraform.integration.model.TemplateStatus;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;
import team.syndicate.utils.JsonUtils;

import java.util.Map;
import java.util.Set;

@Component
public class CadfEventSyndicateExtensionTerraformStackConverter extends AbstractCadfConverter
        implements ICadfConverter<CadfExtensionTerraformStackData> {
    @Override
    public CadfAuditEvent convert(CadfExtensionTerraformStackData cadfExtensionTerraformStackData) {
        throw new UnsupportedOperationException();
    }

    @Override
    public CadfExtensionTerraformStackData unconvert(final CadfAuditEvent cadfAuditEvent) {
        final TemplateStatus status = TemplateStatus.forValue(extractAttachmentContent(cadfAuditEvent, "status"));
        final Set<String> providers = JsonUtils.parseJson(extractAttachmentContent(cadfAuditEvent, "providers"), new TypeReference<>() {});
        final TerraformTemplateStorageInfo storageInfo = JsonUtils.parseJson(extractAttachmentContent(cadfAuditEvent, "storageInfo"), TerraformTemplateStorageInfo.class);
        final Map<String, TerraformUserVariable> variables = JsonUtils.parseJson(
                extractAttachmentContent(cadfAuditEvent, "variables"), new TypeReference<>() {});
        final Map<String, Object> output = JsonUtils.parseJson(
                extractAttachmentContent(cadfAuditEvent, "output"), new TypeReference<>() {});
        final Map<String, Object> metadata = JsonUtils.parseJson(
                extractAttachmentContent(cadfAuditEvent, "metadata"), new TypeReference<>() {});
        return new CadfExtensionTerraformStackData()
                .withStackId(extractAttachmentContent(cadfAuditEvent, "stackId"))
                .withCloud(extractAttachmentContent(cadfAuditEvent, "cloud"))
                .withTenantName(extractAttachmentContent(cadfAuditEvent, "tenantName"))
                .withTemplateId(extractAttachmentContent(cadfAuditEvent, "templateId"))
                .withTemplateName(extractAttachmentContent(cadfAuditEvent, "templateName"))
                .withStatus(status)
                .withDescription(extractAttachmentContent(cadfAuditEvent, "description"))
                .withOwner(extractAttachmentContent(cadfAuditEvent, "owner"))
                .withProviders(providers)
                .withStorageInfo(storageInfo)
                .withSubDirectory(extractAttachmentContent(cadfAuditEvent, "subDirectory"))
                .withModificationTimestamp(extractAttachmentContent(cadfAuditEvent, "modificationTimestamp"))
                .withVariables(variables)
                .withOutput(output)
                .withMetadata(metadata)
                .withErrorMessage(extractAttachmentContent(cadfAuditEvent, "errorMessage"));
    }
}
