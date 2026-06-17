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

import io.maestro3.cadf.converter.ICadfConverter;
import io.maestro3.cadf.model.CadfAuditEvent;
import org.springframework.stereotype.Component;
import team.syndicate.entity.cadf.extension.CadfExtensionScheduleData;
import team.syndicate.management.audit.cadf.converter.AbstractCadfConverter;

@Component
public class CadfEventSyndicateExtensionScheduleConverter extends AbstractCadfConverter implements ICadfConverter<CadfExtensionScheduleData> {

    @Override
    public CadfAuditEvent convert(CadfExtensionScheduleData cadfExtensionScheduleData) {
        throw new UnsupportedOperationException();
    }

    @Override
    public CadfExtensionScheduleData unconvert(CadfAuditEvent cadfAuditEvent) {
        return new CadfExtensionScheduleData()
                .withExtensionId(extractRequiredAttachmentContent(cadfAuditEvent, "extensionId"))
                .withScheduleName(extractAttachmentContent(cadfAuditEvent, "scheduleName"))
                .withCron(extractAttachmentContent(cadfAuditEvent, "cron"))
                .withSecondCron(extractAttachmentContent(cadfAuditEvent, "secondCron"))
                .withNextRun(extractAttachmentContent(cadfAuditEvent, "nextRun"))
                .withDescription(extractAttachmentContent(cadfAuditEvent, "description"))
                .withAction(extractAttachmentContent(cadfAuditEvent, "action"))
                .withSecondAction(extractAttachmentContent(cadfAuditEvent, "secondAction"))
                .withType(extractAttachmentContent(cadfAuditEvent, "type"))
                .withOwner(extractAttachmentContent(cadfAuditEvent, "owner"))
                .withResourceType(extractAttachmentContent(cadfAuditEvent, "resourceType"))
                .withResourceId(extractAttachmentContent(cadfAuditEvent, "resourceId"))
                .withPeriodical(extractBooleanAttachmentValue(cadfAuditEvent, "periodical"));
    }
}
