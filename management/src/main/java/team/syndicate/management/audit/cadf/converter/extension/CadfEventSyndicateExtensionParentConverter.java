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
import team.syndicate.entity.cadf.extension.CadfExtensionParentData;
import team.syndicate.entity.db.parent.Parent;
import team.syndicate.management.audit.cadf.converter.AbstractCadfConverter;
import team.syndicate.utils.JsonUtils;

@Component
public class CadfEventSyndicateExtensionParentConverter extends AbstractCadfConverter implements ICadfConverter<CadfExtensionParentData> {

    @Override
    public CadfAuditEvent convert(CadfExtensionParentData cadfExtensionParentData) {
        throw new UnsupportedOperationException();
    }

    @Override
    public CadfExtensionParentData unconvert(CadfAuditEvent cadfAuditEvent) {
        final Parent parent = JsonUtils.parseJson(extractRequiredAttachmentContent(cadfAuditEvent, "parent"), Parent.class);
        return new CadfExtensionParentData().withParent(parent);
    }
}
