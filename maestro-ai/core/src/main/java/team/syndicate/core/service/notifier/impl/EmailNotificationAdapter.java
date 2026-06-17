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

package team.syndicate.core.service.notifier.impl;

import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.EmailResponse;
import team.syndicate.core.model.SupportedLanguage;
import team.syndicate.core.service.notifier.IEmailNotificationAdapter;
import team.syndicate.entity.db.user.User;
import team.syndicate.entity.reporting.MailAttachment;
import team.syndicate.entity.reporting.MailReceiverList;
import team.syndicate.entity.reporting.params.SendMailParams;
import team.syndicate.management.reporting.IReportingManager;
import team.syndicate.management.service.IUserService;
import team.syndicate.reporting.exception.UserNotFoundException;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class EmailNotificationAdapter implements IEmailNotificationAdapter {
    private final IReportingManager reportingManager;
    private final IUserService userService;
    private final String syndiUser;
    private final String botName;

    @Autowired
    public EmailNotificationAdapter(IReportingManager reportingManager, IUserService userService,
                                    @Value("${reporting.inbound.support.syndi.email}") String syndiUser,
                                    @Value("${ms.teams.bot.name}") String botName) {
        this.reportingManager = reportingManager;
        this.userService = userService;
        this.syndiUser = syndiUser;
        this.botName = botName;
    }

    @Override
    public EmailResponse convert(ChatResponse response) {
        if (response instanceof EmailResponse) {
            return (EmailResponse) response;
        }
        throw new IllegalArgumentException("Response is not of type EmailResponse");
    }

    @Override
    public void sendMessage(ChatRequest request, EmailResponse response) {
        MailReceiverList receiver = new MailReceiverList()
                .withTo(Set.of(request.getRequester().getEmail()));
        Map<String, Object> placeholders = response.getPlaceholders();
        if (CollectionUtils.isEmpty(placeholders)) {
            placeholders = new HashMap<>();
        } else {
            placeholders = new HashMap<>(placeholders);
        }
        placeholders.put("header_title", "Syndi Response");
        placeholders.put("botName", botName);
        placeholders.put("locale", request.getIssue() != null
                ? request.getIssue().getLangCode().getCode()
                : request.getLangCode() != null
                ? request.getLangCode().getCode()
                : SupportedLanguage.ENGLISH.getCode());
        Optional<User> ownerSupportUser = userService.findByEmail(syndiUser);
        if (ownerSupportUser.isEmpty()) {
            throw new UserNotFoundException("Failed to find support email user with email: " + syndiUser);
        }
        String subject = request.getIssue() != null && StringUtils.isNotBlank(request.getIssue().getSubject())
                ? "Re: " + request.getIssue().getSubject() + "[IssueId: " + request.getIssue().getId() + "]"
                : "Support request from " + request.getRequester().getEmail();
        String replyTo = request.getIssue() != null
                ? syndiUser.replace("@", "+%s@".formatted(request.getIssue().getId()))
                : null;
        List<MailAttachment> mailAttachments = fillAttachments(response);

        final SendMailParams params = new SendMailParams()
                .withReceiverList(receiver)
                .withSubject(subject)
                .withReplyTo(replyTo)
                .withInReplyTo(request.getId())
                .withOwner(ownerSupportUser.get().getId())
                .withNotificationId(response.getTemplateName())
                .withDataModel(placeholders)
                .withMailAttachments(mailAttachments);

        reportingManager.sendMail(params);
    }

    @NotNull
    private static List<MailAttachment> fillAttachments(EmailResponse response) {
        List<MailAttachment> mailAttachments = new ArrayList<>();
        Map<String, byte[]> attachments = response.getAttachments();
        if (attachments != null && !attachments.isEmpty()) {
            for (Map.Entry<String, byte[]> entry : attachments.entrySet()) {
                String fileName = entry.getKey();
                byte[] fileData = entry.getValue();
                if (fileData != null && fileData.length > 0) {
                    MailAttachment attachment = new MailAttachment()
                            .withFileName(fileName)
                            .withData(fileData)
                            .withMimeType("image/png");
                    mailAttachments.add(attachment);
                }
            }
        }
        return mailAttachments;
    }

}

