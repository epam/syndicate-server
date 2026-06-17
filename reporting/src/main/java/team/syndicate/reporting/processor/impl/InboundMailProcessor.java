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

package team.syndicate.reporting.processor.impl;


import jakarta.mail.Address;
import jakarta.mail.Header;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.parent.Parent;
import team.syndicate.entity.reporting.MailAttachment;
import team.syndicate.entity.reporting.MailReceiverList;
import team.syndicate.reporting.exception.MailClientError;
import team.syndicate.reporting.handler.IInboundMailHandler;
import team.syndicate.reporting.model.IncomingMail;
import team.syndicate.reporting.model.InvalidMailDto;
import team.syndicate.reporting.model.SesS3Notification;
import team.syndicate.reporting.processor.IInboundMailProcessor;
import team.syndicate.reporting.service.IInvalidEmailProcessor;
import team.syndicate.reporting.service.ISenderValidator;
import team.syndicate.reporting.storage.impl.S3MailLoader;
import team.syndicate.reporting.util.LatestReplyExtractor;
import team.syndicate.utils.JsonUtils;
import team.syndicate.utils.StringUtils;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 03/07/2025
 */
@Service
public class InboundMailProcessor implements IInboundMailProcessor {

    private static final Logger LOG = LoggerFactory.getLogger(InboundMailProcessor.class);

    private final S3MailLoader mailLoader;
    private final ISenderValidator senderValidator;
    private final List<IInboundMailHandler> handlers;
    private final IInvalidEmailProcessor invalidEmailProcessor;

    @Autowired
    public InboundMailProcessor(S3MailLoader mailLoader,
                                ISenderValidator senderValidator,
                                List<IInboundMailHandler> handlers, IInvalidEmailProcessor invalidEmailProcessor) {
        this.mailLoader = mailLoader;
        this.senderValidator = senderValidator;
        this.handlers = handlers;
        this.invalidEmailProcessor = invalidEmailProcessor;
    }

    @Override
    public void process(Parent parent, String sqsBody) {
        SesS3Notification notification = JsonUtils.parseJson(sqsBody, SesS3Notification.class);

        String notificationKey = notification.getReceipt().getAction().getObjectKey();
        byte[] rawMail = mailLoader.loadMail(parent,
                notification.getReceipt().getAction().getBucketName(),
                notificationKey);

        IncomingMail mail = parseMime(rawMail, notificationKey);

        boolean senderValid = senderValidator.isValid(mail.getFrom());
        StringBuilder errorDetails = new StringBuilder();
        handlers.stream()
                .filter(h -> senderValid || h.canProcessUnauthorizedEmails())
                .filter(h -> h.canHandle(mail))
                .forEach(h -> {
                    try {
                        h.handle(mail);
                    } catch (Exception e) {
                        LOG.warn("Inbound handler {} failed on notification {}: {}", h.getClass().getSimpleName(), notificationKey, e.getMessage(), e);
                        errorDetails.append("Handler ")
                                .append(h.getClass().getSimpleName())
                                .append(": ")
                                .append(e.getMessage())
                                .append("; ");
                    }
                });
        boolean hasErrors = !errorDetails.isEmpty();
        if (!senderValid || hasErrors) {
            String reason = !senderValid && hasErrors
                    ? "Invalid sender email and error(s) during email processing"
                    : !senderValid
                    ? "Invalid sender email"
                    : "Error(s) during email processing";
            String errorDetailsStr = hasErrors ? errorDetails.toString() : null;
            invalidEmailProcessor.processEmail(new InvalidMailDto(mail, reason, errorDetailsStr));
        }
    }

    private IncomingMail parseMime(byte[] raw, String notificationKey) {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(raw)) {
            Session session = Session.getDefaultInstance(new Properties());
            MimeMessage message = new MimeMessage(session, bis);
            IncomingMail mail = new IncomingMail();

            mail.withFrom(((InternetAddress) message.getFrom()[0]).getAddress());
            mail.withSubject(Optional.ofNullable(message.getSubject()).orElse(""));
            mail.withReceiverList(getReceivers(message));
            mail.withRaw(raw);
            extractBodies(message, mail);
            mail.withHtmlLatestBody(LatestReplyExtractor.extract(mail.getHtmlBody()));
            mail.withId(message.getMessageID() != null ? message.getMessageID() : notificationKey);
            mail.withMetadata(extractMetadata(message));
            return mail;
        } catch (Exception e) {
            throw new MailClientError("Cannot parse MIME message (%s): %s".formatted(notificationKey, e.getMessage()), e);
        }
    }

    private Map<String, String> extractMetadata(MimeMessage message) throws MessagingException {
        Map<String, String> metadata = new HashMap<>();
        Enumeration<?> headers = message.getAllHeaders();
        while (headers.hasMoreElements()) {
            Header h = (Header) headers.nextElement();
            metadata.put(h.getName(), h.getValue());
        }
        return metadata;
    }

    private MailReceiverList getReceivers(MimeMessage message) throws MessagingException {
        Address[] to = message.getRecipients(Message.RecipientType.TO);
        Address[] cc = message.getRecipients(Message.RecipientType.CC);
        Address[] bcc = message.getRecipients(Message.RecipientType.BCC);
        return new MailReceiverList()
                .withTo(to == null ? Set.of() : extractAddresses(to))
                .withCc(cc == null ? Set.of() : extractAddresses(cc))
                .withBcc(bcc == null ? Set.of() : extractAddresses(bcc));
    }

    private Set<String> extractAddresses(Address[] to) {
        return Arrays.stream(to)
                .map(address -> {
                    if (address instanceof InternetAddress internetAddress) {
                        return internetAddress.getAddress();
                    }
                    return address.toString();
                })
                .filter(address -> !address.isBlank())
                .collect(Collectors.toSet());
    }

    private void extractBodies(Part part, IncomingMail mail) throws Exception {
        if (part.isMimeType("image/*")) {
            // Extract attachment
            String contentId = part instanceof MimeBodyPart
                    ? ((MimeBodyPart) part).getContentID()
                    : "";
            MailAttachment attachment = new MailAttachment()
                    .withFileName(part.getFileName())
                    .withMimeType(part.getContentType())
                    .withContentId(StringUtils.isBlank(contentId) ? "" : contentId.replaceAll("[<>]", ""))
                    .withData(part.getInputStream().readAllBytes());
            mail.addAttachment(attachment);
        } else if (part.isMimeType("text/plain") && mail.getTextBody() == null) {
            mail.withTextBody((String) part.getContent());
        } else if (part.isMimeType("text/html") && mail.getHtmlBody() == null) {
            mail.withHtmlBody((String) part.getContent());
        } else if (part.getContent() instanceof MimeMultipart mimeMultipart) {
            for (int i = 0; i < mimeMultipart.getCount(); i++) {
                extractBodies(mimeMultipart.getBodyPart(i), mail);
            }
        }
    }
}
