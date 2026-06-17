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

package team.syndicate.reporting.sender.impl;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.internet.MimeUtility;
import jakarta.mail.util.ByteArrayDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.LimitExceededException;
import software.amazon.awssdk.services.ses.model.RawMessage;
import software.amazon.awssdk.services.ses.model.SendEmailRequest;
import software.amazon.awssdk.services.ses.model.SendRawEmailRequest;
import team.syndicate.entity.db.parent.Parent;
import team.syndicate.entity.reporting.MailAttachment;
import team.syndicate.entity.reporting.MailReceiverList;
import team.syndicate.reporting.client.IClientProvider;
import team.syndicate.reporting.exception.ThrottlingException;
import team.syndicate.reporting.model.MailNotification;
import team.syndicate.reporting.processor.IOutgoingMailPostProcessor;
import team.syndicate.reporting.rendering.IMailTemplateRender;
import team.syndicate.reporting.sender.AbstractMailSender;
import team.syndicate.utils.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Properties;

@Service
public class AwsSesMailSender extends AbstractMailSender {
    private static final Logger LOG = LoggerFactory.getLogger(AwsSesMailSender.class);
    private static final String EMAIL_SENDING_LIMIT_EXCEEDED_MESSAGE = "Email sending limit exceeded: %s";

    private final IClientProvider<SesClient> clientProvider;

    @Autowired
    public AwsSesMailSender(IMailTemplateRender render,
                            IClientProvider<SesClient> clientProvider,
                            List<IOutgoingMailPostProcessor> postProcessors) {
        super(render, postProcessors);
        this.clientProvider = clientProvider;
    }

    @Override
    protected MimeMessage doSend(final MailNotification notification,
                          final String content) {
        final Parent reportingParent = notification.getParent();
        final SesClient sesClient = clientProvider.getClient(reportingParent);
        final MailReceiverList receiverList = notification.getReceiverList();
        final List<MailAttachment> attachments = notification.getAttachments();

        if (isSimpleEmail(notification)) {
            sendSimpleEmail(notification, content, receiverList, sesClient);
            return null; // TODO - migrate to sendEmailWithAttachments
        } else {
            try {
                return sendEmailWithAttachments(notification, content, receiverList, attachments, sesClient);
            } catch (ThrottlingException e) {
                throw e;
            } catch (Exception e) {
                LOG.error("Failed to send email with attachments, sending simple email", e);
                sendSimpleEmail(notification, content, receiverList, sesClient);
                return null;
            }
        }
    }

    private static boolean isSimpleEmail(MailNotification notification) {
        return (notification.getAttachments() == null || notification.getAttachments().isEmpty())
                && StringUtils.isBlank(notification.getInReplyTo());
    }

    private void sendSimpleEmail(MailNotification notification, String content, MailReceiverList receiverList, SesClient sesClient) {
        final SendEmailRequest request = SendEmailRequest.builder()
                .destination(destination -> destination.toAddresses(receiverList.getTo())
                        .ccAddresses(receiverList.getCc())
                        .bccAddresses(receiverList.getBcc()))
                .message(message -> message.subject(c -> c.data(notification.getSubject()))
                        .body(body -> body.html(c -> c.data(content))))
                .source(notification.getFrom())
                .replyToAddresses(StringUtils.isBlank(notification.getReplyTo()) ? notification.getFrom() : notification.getReplyTo())
                .build();
        try {
            sesClient.sendEmail(request);
        } catch (RuntimeException e) {
            handleException(e);
        }
    }

    private MimeMessage sendEmailWithAttachments(MailNotification notification, String content, MailReceiverList receiverList,
                                                 List<MailAttachment> attachments, SesClient sesClient) throws MessagingException, IOException {
        Session session = Session.getInstance(new Properties());
        MimeMessage mimeMessage = new MimeMessage(session);
        mimeMessage.setFrom(new InternetAddress(notification.getFrom()));
        mimeMessage.setRecipients(Message.RecipientType.TO, InternetAddress.parse(receiverList.getToCsv()));
        if (receiverList.getCc() != null && !receiverList.getCc().isEmpty()) {
            mimeMessage.setRecipients(Message.RecipientType.CC, InternetAddress.parse(receiverList.getCcCsv()));
        }
        if (receiverList.getBcc() != null && !receiverList.getBcc().isEmpty()) {
            mimeMessage.setRecipients(Message.RecipientType.BCC, InternetAddress.parse(receiverList.getBccCsv()));
        }
        mimeMessage.setSubject(notification.getSubject(), "UTF-8");

        String replyTo = notification.getReplyTo();
        if (StringUtils.isBlank(replyTo)) {
            replyTo = notification.getFrom();
        }
        mimeMessage.setReplyTo(InternetAddress.parse(replyTo));

        String inReplyTo = notification.getInReplyTo();
        if (StringUtils.isNotBlank(inReplyTo)) {
            mimeMessage.setHeader("In-Reply-To", inReplyTo);
            mimeMessage.setHeader("References", inReplyTo);
        }

        MimeBodyPart htmlPart = new MimeBodyPart();
        htmlPart.setContent(content, "text/html; charset=UTF-8");

        mimeMessage.setContent(getMimeMultipart(attachments, htmlPart));
        mimeMessage.saveChanges();

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        mimeMessage.writeTo(outputStream);
        RawMessage rawMessage = RawMessage.builder().data(SdkBytes.fromByteArray(outputStream.toByteArray())).build();
        SendRawEmailRequest rawEmailRequest = SendRawEmailRequest.builder().rawMessage(rawMessage).build();
        try {
            sesClient.sendRawEmail(rawEmailRequest);
            return mimeMessage;
        } catch (RuntimeException e) {
            handleException(e);
        }
        return null;
    }

    private MimeMultipart getMimeMultipart(List<MailAttachment> attachments, MimeBodyPart htmlPart) throws MessagingException, UnsupportedEncodingException {
        MimeMultipart multipart = new MimeMultipart();
        multipart.addBodyPart(htmlPart);

        if (attachments != null) {
            for (MailAttachment attachment : attachments) {
                MimeBodyPart attachmentPart = new MimeBodyPart();
                ByteArrayDataSource dataSource = new ByteArrayDataSource(attachment.getData(), attachment.getMimeType());
                attachmentPart.setDataHandler(new jakarta.activation.DataHandler(dataSource));
                attachmentPart.setFileName(MimeUtility.encodeText(attachment.getFileName(), "UTF-8", null));
                multipart.addBodyPart(attachmentPart);
            }
        }
        return multipart;
    }

    private void handleException(final RuntimeException e) {
        if (e instanceof LimitExceededException) {
            final String errorMessage = String.format(EMAIL_SENDING_LIMIT_EXCEEDED_MESSAGE, e.getMessage());
            LOG.error(errorMessage);
            throw new ThrottlingException(errorMessage);
        }
        throw e;
    }
}
