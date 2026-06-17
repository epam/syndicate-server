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

package team.syndicate.reporting.sender;

import jakarta.annotation.Nullable;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import team.syndicate.reporting.model.MailNotification;
import team.syndicate.reporting.processor.IOutgoingMailPostProcessor;
import team.syndicate.reporting.rendering.IMailTemplateRender;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class AbstractMailSender implements IMailSender {

    private static final Logger LOG = LoggerFactory.getLogger(AbstractMailSender.class);

    private final IMailTemplateRender templateRender;
    private final List<IOutgoingMailPostProcessor> postProcessors;

    protected AbstractMailSender(IMailTemplateRender templateRender,
                                 List<IOutgoingMailPostProcessor> postProcessors) {
        this.templateRender = Objects.requireNonNull(templateRender, "templateRender must not be null");
        this.postProcessors = postProcessors == null ? Collections.emptyList() : List.copyOf(postProcessors);
    }

    @Override
    public void send(final MailNotification notification) {
        final String mailContent = templateRender.doRender(notification.getOwner(), notification.getNotificationId(), notification.getDataModel());
        MimeMessage sentMessage = doSend(notification, mailContent);
        if (sentMessage != null && !postProcessors.isEmpty()) {
            for (IOutgoingMailPostProcessor processor : postProcessors) {
                try {
                    processor.handle(sentMessage);
                } catch (Exception e) {
                    LOG.error("Post processor {} failed: {}", processor.getClass().getSimpleName(), e.getMessage(), e);
                }
            }
        }
    }

    @Nullable
    protected abstract MimeMessage doSend(final MailNotification notification,
                                          final String content);
}
