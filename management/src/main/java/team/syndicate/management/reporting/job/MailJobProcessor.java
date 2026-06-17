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

package team.syndicate.management.reporting.job;

import com.fasterxml.jackson.core.type.TypeReference;
import io.maestro3.job.engine.IJobProcessor;
import io.maestro3.job.engine.exception.JobPostponeException;
import io.maestro3.job.engine.model.IJobDefinition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.parent.Parent;
import team.syndicate.entity.db.parent.ParentType;
import team.syndicate.entity.db.reporting.UserMailTemplate;
import team.syndicate.entity.reporting.MailAttachment;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.model.reporting.MailJobData;
import team.syndicate.management.service.IParentService;
import team.syndicate.management.service.IUserMailTemplateService;
import team.syndicate.management.utils.SlidingWindowRateLimiter;
import team.syndicate.reporting.exception.TemplateRenderingException;
import team.syndicate.reporting.model.MailNotification;
import team.syndicate.reporting.sender.IMailSender;
import team.syndicate.reporting.service.IEmailAttachmentService;
import team.syndicate.utils.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class MailJobProcessor implements IJobProcessor<MailJobData> {

    public static final IJobDefinition<MailJobData> JOB_DEFINITION = new IJobDefinition<>() {
        @Override
        public String getProcessorType() {
            return "MAIL_NOTIFICATION_PROCESSOR";
        }

        @Override
        public TypeReference<MailJobData> getClassReference() {
            return new TypeReference<>() {};
        }
    };

    private final IUserMailTemplateService userMailTemplateService;
    private final IParentService parentService;
    private final IMailSender sender;
    private final IEmailAttachmentService emailAttachmentService;
    private final SlidingWindowRateLimiter rateLimiter;

    @Autowired
    public MailJobProcessor(IUserMailTemplateService userMailTemplateService, IParentService parentService,
                            IMailSender sender, IEmailAttachmentService emailAttachmentService,
                            @Value("${reporting.rate.limiter.maxRequestsPerSecond:14}") int maxRequestsPerSecond) {
        this.userMailTemplateService = userMailTemplateService;
        this.parentService = parentService;
        this.sender = sender;
        this.emailAttachmentService = emailAttachmentService;
        this.rateLimiter = new SlidingWindowRateLimiter(maxRequestsPerSecond);
    }

    @Override
    public IJobDefinition<MailJobData> getJobDefinition() {
        return JOB_DEFINITION;
    }

    @Override
    public void execute(final MailJobData data) throws Exception {
        final UserMailTemplate userMailTemplate = userMailTemplateService.find(data.getMailTemplateId())
                .orElseThrow(() -> new ResourceNotFoundException("User mail template", data.getMailTemplateId()));
        final Parent parent = parentService.find(ParentType.REPORTING).orElseThrow();
        final MailNotification mailNotification = new MailNotification()
                .withParent(parent)
                .withReplyTo(data.getReplyTo())
                .withInReplyTo(data.getInReplyTo())
                .withFrom(data.getFrom())
                .withReceiverList(data.getReceiverList())
                .withSubject(data.getSubject())
                .withNotificationId(userMailTemplate.getNotificationId())
                .withDataModel(data.getDataModel())
                .withAttachments(getAttachmentContent(data))
                .withOwner(userMailTemplate.getOwner());

        final boolean approved = rateLimiter.tryReserve(mailNotification.getReceiverList().getTotalReceiverCount());
        if (!approved) {
            throw new JobPostponeException("Rate limit exceeded");
        }
        try {
            sender.send(mailNotification);
        } catch (TemplateRenderingException e) {
            throw e;
        } catch (Exception e) {
            throw new JobPostponeException(e.getMessage(), e);
        }
    }

    private List<MailAttachment> getAttachmentContent(MailJobData data) throws Exception {
        List<MailAttachment> attachments = data.getAttachments();
        if (CollectionUtils.isEmpty(attachments)) {
            return Collections.emptyList();
        }
        for (MailAttachment attachment : attachments) {
            attachment.withData(emailAttachmentService.getAttachmentContent(attachment.getAttachmentId()));
        }
        return attachments;
    }
}
