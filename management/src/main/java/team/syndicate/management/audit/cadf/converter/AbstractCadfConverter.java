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

package team.syndicate.management.audit.cadf.converter;

import io.maestro3.cadf.model.CadfAttachment;
import io.maestro3.cadf.model.CadfAuditEvent;
import io.maestro3.cadf.model.CadfResource;
import team.syndicate.utils.Asserts;
import team.syndicate.utils.CollectionUtils;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class AbstractCadfConverter {

    private static final Pattern PRIVATE_AGENT_INITIATOR_PATTERN = Pattern.compile("agent:(.+)");

    protected <T> CadfAttachment<T> extractAttachment(CadfAuditEvent cadfEvent, String attachmentName) {
        List<CadfAttachment> attachments = cadfEvent.getAttachments();
        if (CollectionUtils.isEmpty(attachments)) {
            return null;
        }

        return Optional.ofNullable(cadfEvent.getAttachments())
                .stream()
                .flatMap(Collection::stream)
                .filter(cadfAttachment -> cadfAttachment.getName().equals(attachmentName))
                .findFirst()
                .orElse(null);
    }

    protected <T> T extractAttachmentContent(CadfAuditEvent cadfEvent, String attachmentName) {
        CadfAttachment<T> attachment = extractAttachment(cadfEvent, attachmentName);
        return Optional.ofNullable(attachment).map(CadfAttachment::getContent).orElse(null);
    }

    protected boolean extractBooleanAttachmentValue(CadfAuditEvent cadfAuditEvent, String attachmentName) {
        final Boolean value = extractAttachmentContent(cadfAuditEvent, attachmentName);
        return Optional.ofNullable(value).orElse(false);
    }

    protected <T> T extractRequiredAttachmentContent(CadfAuditEvent cadfAuditEvent, String attachmentName) {
        final T attachmentContent = extractAttachmentContent(cadfAuditEvent, attachmentName);
        Asserts.notNull(attachmentContent, attachmentName);
        return attachmentContent;
    }

    protected String extractPrivateAgentName(final CadfAuditEvent cadfAuditEvent) {
        final CadfResource initiator = cadfAuditEvent.getInitiator();
        final String initiatorId = initiator.getId();
        final Matcher matcher = PRIVATE_AGENT_INITIATOR_PATTERN.matcher(initiatorId);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Got malformed private agent initiator id: " + initiatorId);
        }
        return matcher.group(1);
    }
}
