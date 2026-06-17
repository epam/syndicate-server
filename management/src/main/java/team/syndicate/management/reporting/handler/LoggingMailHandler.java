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

package team.syndicate.management.reporting.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import team.syndicate.reporting.handler.IInboundMailHandler;
import team.syndicate.reporting.model.IncomingMail;

@Component
@Order()
public class LoggingMailHandler implements IInboundMailHandler {

    private static final Logger LOG = LoggerFactory.getLogger(LoggingMailHandler.class);

    @Override
    public boolean canHandle(IncomingMail mail) {
        // This handler can handle all incoming mails
        return true;
    }

    @Override
    public boolean canProcessUnauthorizedEmails() {
        // This handler can log unauthorized emails
        return true;
    }

    @Override
    public void handle(IncomingMail mail) {
        LOG.info("Inbound mail received: from='{}', subject='{}'", mail.getFrom(), mail.getSubject());
        LOG.info("Raw body exists: {}, html body exists: {}", mail.getTextBody() != null, mail.getHtmlBody() != null);
    }
}
