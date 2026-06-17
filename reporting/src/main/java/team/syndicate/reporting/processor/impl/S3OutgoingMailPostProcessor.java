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
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import team.syndicate.reporting.client.IClientProvider;
import team.syndicate.reporting.client.IReportingParentProvider;
import team.syndicate.reporting.policy.OutgoingEmailS3StorePolicy;
import team.syndicate.reporting.processor.IOutgoingMailPostProcessor;

import java.io.ByteArrayOutputStream;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Saves raw outgoing mime messages to S3 if sender address is allowed by provided policy.
 */
@Service
public class S3OutgoingMailPostProcessor implements IOutgoingMailPostProcessor {
    private static final Logger log = LoggerFactory.getLogger(S3OutgoingMailPostProcessor.class);

    private final String bucketName;
    private final String bucketPrefix;
    private final IReportingParentProvider reportingParentProvider;
    private final IClientProvider<S3Client> clientProvider;
    private final OutgoingEmailS3StorePolicy policy; // may be null if not provided

    @Autowired
    public S3OutgoingMailPostProcessor(@Value("${reporting.attachments.bucket.name}") String bucketName,
                                       @Value("${reporting.outgoing.mail.bucket.prefix}") String bucketPrefix,
                                       IClientProvider<S3Client> clientProvider,
                                       IReportingParentProvider reportingParentProvider,
                                       Optional<OutgoingEmailS3StorePolicy> policyOptional) {
        this.bucketName = bucketName;
        this.bucketPrefix = bucketPrefix;
        this.clientProvider = clientProvider;
        this.reportingParentProvider = reportingParentProvider;
        this.policy = policyOptional.orElse(null);
    }

    @Override
    public void handle(MimeMessage message) {
        try {
            if (policy == null) {
                return;
            }
            String sender = extractSender(message);
            if (sender == null) {
                return;
            }
            if (!policy.allow(sender)) {
                return;
            }
            byte[] raw = serialize(message);
            store(raw);
        } catch (Exception e) {
            log.warn("Failed to post-process outgoing mail for S3 storage: {}", e.getMessage(), e);
        }
    }

    private void store(byte[] raw) {
        try {
            S3Client s3Client = clientProvider.getClient(reportingParentProvider.getParent());
            String key = bucketPrefix + "/" + UUID.randomUUID();
            s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucketName)
                            .key(key)
                            .build(),
                    RequestBody.fromBytes(raw)
            );
            if (log.isDebugEnabled()) {
                log.debug("Stored outgoing email to S3 bucket='{}' key='{}' size={} bytes", bucketName, key, raw.length);
            }
        } catch (Exception e) {
            log.warn("Unable to store outgoing email to S3: {}", e.getMessage(), e);
        }
    }

    private String extractSender(MimeMessage message) {
        try {
            Address[] from = message.getFrom();
            if (from == null || from.length == 0) {
                return null;
            }
            return Stream.of(from)
                    .filter(InternetAddress.class::isInstance)
                    .map(a -> (InternetAddress) a)
                    .map(InternetAddress::getAddress)
                    .filter(s -> s != null && !s.isBlank())
                    .map(s -> s.toLowerCase(Locale.ROOT).trim())
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            log.debug("Failed to extract sender: {}", e.getMessage());
            return null;
        }
    }

    private byte[] serialize(MimeMessage message) {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            message.writeTo(bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize mime message", e);
        }
    }
}
