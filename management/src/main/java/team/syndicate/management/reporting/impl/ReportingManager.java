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

package team.syndicate.management.reporting.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.reporting.UserMailTemplate;
import team.syndicate.entity.db.user.User;
import team.syndicate.entity.reporting.MailAttachment;
import team.syndicate.entity.reporting.MailReceiverList;
import team.syndicate.entity.reporting.SystemSharedResource;
import team.syndicate.entity.reporting.UserMailTemplateDetails;
import team.syndicate.entity.reporting.params.CreateUserMailTemplateParams;
import team.syndicate.entity.reporting.params.DeleteUserMailTemplateParams;
import team.syndicate.entity.reporting.params.GetSystemSharedResourceParams;
import team.syndicate.entity.reporting.params.GetUserMailTemplateParams;
import team.syndicate.entity.reporting.params.ListUserMailTemplatesParams;
import team.syndicate.entity.reporting.params.SendMailParams;
import team.syndicate.entity.reporting.params.UpdateUserMailTemplateParams;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.exception.api.ConflictException;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.model.reporting.MailJobData;
import team.syndicate.management.reporting.IReportingManager;
import team.syndicate.management.reporting.job.MailJobProcessor;
import team.syndicate.management.service.IJobService;
import team.syndicate.management.service.IMailWhitelistService;
import team.syndicate.management.service.IUserMailTemplateService;
import team.syndicate.management.service.IUserService;
import team.syndicate.reporting.exception.ResourceNotReadyException;
import team.syndicate.reporting.exception.TemplateValidationException;
import team.syndicate.reporting.rendering.IMailTemplateRender;
import team.syndicate.reporting.service.IEmailAttachmentService;
import team.syndicate.reporting.storage.IMailTemplateFileManager;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.StringUtils;
import team.syndicate.utils.ValidationUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class ReportingManager implements IReportingManager {

    private static final String RESOURCE_NOT_READY_ERROR_MESSAGE = "The requested resource with short ID '%s' is not in the cache. Please execute the 'list' operation to load all available resources and try again.";
    private static final int MAX_RECEIVER_COUNT = 50;
    private static final int MAX_POSTPONE_DAYS = 7;
    private static final long MAX_POSTPONE_MILLIS = TimeUnit.DAYS.toMillis(MAX_POSTPONE_DAYS);

    private final IUserMailTemplateService userMailTemplateService;
    private final IMailTemplateRender templateRender;
    private final IMailTemplateFileManager fileManager;
    private final IUserService userService;
    private final IJobService jobService;
    private final IMailWhitelistService whitelistService;
    private final IEmailAttachmentService emailAttachmentService;

    @Autowired
    public ReportingManager(IUserMailTemplateService userMailTemplateService,
                            IMailTemplateRender templateRender,
                            IMailTemplateFileManager fileManager,
                            IUserService userService,
                            IJobService jobService,
                            IMailWhitelistService whitelistService, IEmailAttachmentService emailAttachmentService) {
        this.userMailTemplateService = userMailTemplateService;
        this.templateRender = templateRender;
        this.fileManager = fileManager;
        this.userService = userService;
        this.jobService = jobService;
        this.whitelistService = whitelistService;
        this.emailAttachmentService = emailAttachmentService;
    }

    @Override
    public UserMailTemplate createUserTemplate(final CreateUserMailTemplateParams params) {
        ValidationUtils.validate(params);
        final boolean userTemplateExists = userMailTemplateService.exists(params.getOwner(), params.getNotificationId());
        if (userTemplateExists) {
            throw new ConflictException(String.format("Mail template for notification ID '%s' already exists", params.getNotificationId()));
        }

        validateAndSaveTemplateContent(params.getOwner(), params.getNotificationId(), params.getTemplateContent());

        final UserMailTemplate userMailTemplate = new UserMailTemplate()
                .withOwner(params.getOwner())
                .withNotificationId(params.getNotificationId())
                .withDescription(params.getDescription());
        userMailTemplateService.save(userMailTemplate);
        return userMailTemplate;
    }

    @Override
    public Collection<UserMailTemplate> listUserTemplates(final ListUserMailTemplatesParams params) {
        ValidationUtils.validate(params);
        return userMailTemplateService.list(params.getOwner()).stream()
                .sorted(Comparator.comparing(UserMailTemplate::getNotificationId))
                .toList();
    }

    @Override
    public UserMailTemplateDetails getUserTemplate(final GetUserMailTemplateParams params) {
        ValidationUtils.validate(params);
        final UserMailTemplate userMailTemplate = getUserMailTemplate(params.getOwner(), params.getNotificationId());

        final byte[] templateContent = fileManager.getAsBytes(params.getOwner(), params.getNotificationId());
        return new UserMailTemplateDetails()
                .withMailTemplateInfo(userMailTemplate)
                .withContent(new String(templateContent));
    }

    @Override
    public UserMailTemplate updateUserTemplate(final UpdateUserMailTemplateParams params) {
        ValidationUtils.validate(params);
        final String owner = params.getOwner();
        final String notificationId = params.getNotificationId();
        final String templateContent = params.getTemplateContent();
        final String description = params.getDescription();
        if (StringUtils.isBlank(templateContent) && StringUtils.isBlank(description)) {
            throw new BadRequestException("At least one field (templateContent or description) must be provided");
        }

        final UserMailTemplate userMailTemplate = getUserMailTemplate(owner, notificationId);
        if (StringUtils.isNotBlank(templateContent)) {
            validateAndSaveTemplateContent(owner, notificationId, templateContent);
        }
        if (StringUtils.isNotBlank(description)) {
            userMailTemplate.withDescription(description);
        }
        userMailTemplateService.update(userMailTemplate);
        return userMailTemplate;
    }

    @Override
    public void deleteUserTemplate(final DeleteUserMailTemplateParams params) {
        ValidationUtils.validate(params);
        final String owner = params.getOwner();
        final String notificationId = params.getNotificationId();

        final UserMailTemplate userMailTemplate = getUserMailTemplate(owner, notificationId);
        fileManager.delete(owner, notificationId);
        userMailTemplateService.remove(userMailTemplate);
    }

    private void validateAndSaveTemplateContent(final String owner,
                                                final String notificationId,
                                                final String templateContent) {
        try {
            templateRender.validate(owner, notificationId, templateContent);
        } catch (TemplateValidationException e) {
            throw new BadRequestException(e.getMessage());
        }

        fileManager.save(owner, notificationId, templateContent);
    }

    private UserMailTemplate getUserMailTemplate(final String owner, final String notificationId) {
        return userMailTemplateService.find(owner, notificationId)
                .orElseThrow(() -> new ResourceNotFoundException(String.format("Mail template for notification ID '%s' not found", notificationId)));
    }

    @Override
    public Collection<SystemSharedResource> listSystemSharedResources() {
        return fileManager.listSystemResources();
    }

    @Override
    public SystemSharedResource getSystemSharedResource(final GetSystemSharedResourceParams params) {
        ValidationUtils.validate(params);
        try {
            return fileManager.getSystemResource(params.getId());
        } catch (ResourceNotReadyException e) {
            throw new ConflictException(String.format(RESOURCE_NOT_READY_ERROR_MESSAGE, params.getId()));
        }
    }

    @Override
    public byte[] getSystemSharedResourceContent(final GetSystemSharedResourceParams params) {
        ValidationUtils.validate(params);
        try {
            return fileManager.getSystemResourceContent(params.getId());
        } catch (ResourceNotReadyException e) {
            throw new ConflictException(String.format(RESOURCE_NOT_READY_ERROR_MESSAGE, params.getId()));
        }
    }

    @Override
    public void sendMail(final SendMailParams params) {
        ValidationUtils.validate(params);
        validateReceivers(params);
        validateTimestamp(params);
        final User user = userService.findById(params.getOwner()).orElseThrow();
        final UserMailTemplate userMailTemplate = getUserMailTemplate(params.getOwner(), params.getNotificationId());
        List<MailAttachment> mailAttachments = storeAttachments(params);
        final MailJobData jobData = new MailJobData()
                .withFrom(user.getEmail())
                .withReplyTo(params.getReplyTo())
                .withInReplyTo(params.getInReplyTo())
                .withReceiverList(params.getReceiverList())
                .withSubject(params.getSubject())
                .withMailTemplateId(userMailTemplate.getId())
                .withAttachments(mailAttachments)
                .withDataModel(params.getDataModel());
        final Date date = Optional.ofNullable(params.getTimestamp())
                .map(Date::new)
                .orElse(new Date());
        jobService.addPostponedJob(MailJobProcessor.JOB_DEFINITION, jobData, date, params.getPriority());
    }

    private List<MailAttachment> storeAttachments(SendMailParams params) {
        List<MailAttachment> mailAttachments = params.getMailAttachments();
        if (CollectionUtils.isEmpty(mailAttachments)) {
            return Collections.emptyList();
        }
        for (MailAttachment mailAttachment : mailAttachments) {
            String id = UUID.randomUUID().toString();
            mailAttachment.withAttachmentId(id);
            emailAttachmentService.storeAttachment(id, mailAttachment.getData());
            mailAttachment.withData(null);
        }
        return mailAttachments;
    }

    private void validateReceivers(final SendMailParams params) {
        final MailReceiverList receiverList = params.getReceiverList();
        if (receiverList.getTotalReceiverCount() > MAX_RECEIVER_COUNT) {
            throw new BadRequestException();
        }
        try {
            whitelistService.validateReceivers(params.getReceiverList());
        } catch (Exception e) {
            throw new BadRequestException("The receiver list is invalid");
        }
    }

    private void validateTimestamp(final SendMailParams params) {
        final Long timestamp = params.getTimestamp();
        if (timestamp == null) {
            return;
        }

        final long now = System.currentTimeMillis();
        if (timestamp < now) {
            throw new BadRequestException("Scheduled time cannot be in the past");
        }

        if (timestamp > now + MAX_POSTPONE_MILLIS) {
            throw new BadRequestException(String.format("The specified timestamp exceeds the maximum allowed scheduling limit of %d days", MAX_POSTPONE_DAYS));
        }
    }
}
