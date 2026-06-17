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

package team.syndicate.reporting.listener;

import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.parent.Parent;
import team.syndicate.reporting.client.IReportingParentProvider;
import team.syndicate.reporting.processor.IInboundMailProcessor;

/**
 * @author Serhii Akhmetshin
 * Created: 03/07/2025
 */
@Service
public class MailInboundQueueListener {
    private static final Logger LOG = LoggerFactory.getLogger(MailInboundQueueListener.class);

    private final IInboundMailProcessor mailProcessor;
    private final Parent reportingParent;

    @Autowired
    public MailInboundQueueListener(IInboundMailProcessor mailProcessor,
                                    IReportingParentProvider parentService) {
        this.mailProcessor = mailProcessor;
        this.reportingParent = parentService.getParent();
    }

    @SqsListener(queueNames = "${reporting.inbound.queue}",
            factory = "reportingSqsListenerFactory")
    public void handleMessage(String body) {
        try {
            LOG.info("Received inbound mail message");
            mailProcessor.process(reportingParent, body);
        } catch (Exception e) {
            LOG.error("Failed to process inbound mail", e);
        }
    }
}
