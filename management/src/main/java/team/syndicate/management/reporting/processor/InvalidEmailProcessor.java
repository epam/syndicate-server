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

package team.syndicate.management.reporting.processor;

import io.maestro3.job.engine.model.IJob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.user.User;
import team.syndicate.entity.reporting.MailAttachment;
import team.syndicate.entity.reporting.MailReceiverList;
import team.syndicate.entity.reporting.params.SendMailParams;
import team.syndicate.management.reporting.IReportingManager;
import team.syndicate.management.service.IUserService;
import team.syndicate.reporting.exception.UserNotFoundException;
import team.syndicate.reporting.model.IncomingMail;
import team.syndicate.reporting.model.InvalidMailDto;
import team.syndicate.reporting.service.IInvalidEmailProcessor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * @author Serhii Akhmetshin
 * Created: 03/07/2025
 */
@Service
public class InvalidEmailProcessor implements IInvalidEmailProcessor {
    private static final Logger LOG = LoggerFactory.getLogger(InvalidEmailProcessor.class);

    private final IReportingManager reportingManager;
    private final String invalidSenderEmail;
    private final String receiverEmail;
    private final IUserService userService;

    @Autowired
    public InvalidEmailProcessor(IReportingManager reportingManager,
                                 @Value("${reporting.inbound.support.resend.email}")String invalidSenderEmail,
                                 @Value("${reporting.inbound.support.syndi.email}") String receiverEmail,
                                 IUserService userService) {
        this.reportingManager = reportingManager;
        this.receiverEmail = receiverEmail;
        this.invalidSenderEmail = invalidSenderEmail;
        this.userService = userService;
    }

    public void processEmail(InvalidMailDto dto) {
        IncomingMail mail = dto.mail();
        String reason = dto.reason();
        String details = dto.details();
        LOG.warn("Invalid email from '{}', forwarding to {}, reason: {}", mail.getFrom(), invalidSenderEmail, reason);

        MailReceiverList receiver = new MailReceiverList()
                .withTo(Set.of(invalidSenderEmail));

        Map<String, Object> data = new HashMap<>();
        data.put("header_title", "Email processing failed");
        data.put("originalSubject", mail.getSubject());
        data.put("originalFrom", mail.getFrom());
        data.put("reason", reason);
        data.put("details", details);
        MailAttachment original = new MailAttachment()
                .withFileName("original.eml")
                .withMimeType("message/rfc822")
                .withData(mail.getRaw());
        Optional<User> ownerSupportUser = userService.findByEmail(receiverEmail);
        if (ownerSupportUser.isEmpty()){
            throw new UserNotFoundException("Failed to find support email user with email: " + receiverEmail);
        }
        final SendMailParams params = new SendMailParams()
                .withReceiverList(receiver)
                .withSubject("INVALID SENDER: " + mail.getSubject())
                .withOwner(ownerSupportUser.get().getId())
                .withNotificationId("invalid_sender_forward")
                .withDataModel(data)
                .withMailAttachments(List.of(original))
                .withPriority(IJob.MIN_PRIORITY_VALUE);

        reportingManager.sendMail(params);
    }

}
