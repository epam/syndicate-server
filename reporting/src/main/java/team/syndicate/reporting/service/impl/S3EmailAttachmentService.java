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

package team.syndicate.reporting.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import team.syndicate.reporting.client.IClientProvider;
import team.syndicate.reporting.client.IReportingParentProvider;
import team.syndicate.reporting.service.IEmailAttachmentService;

/**
 * @author Serhii Akhmetshin
 * Created: 10/07/2025
 */
@Service
public class S3EmailAttachmentService implements IEmailAttachmentService {
    private final String bucketName;
    private final String bucketPrefix;
    private final IReportingParentProvider reportingParentProvider;
    private final IClientProvider<S3Client> clientProvider;

    @Autowired
    public S3EmailAttachmentService(@Value("${reporting.attachments.bucket.name}") String bucketName,
                                    @Value("${reporting.attachments.bucket.prefix}") String bucketPrefix,
                                    IClientProvider<S3Client> clientProvider,
                                    IReportingParentProvider reportingParentProvider) {
        this.bucketName = bucketName;
        this.reportingParentProvider = reportingParentProvider;
        this.bucketPrefix = bucketPrefix;
        this.clientProvider = clientProvider;
    }

    @Override
    public void storeAttachment(String attachmentId, byte[] content) {
        S3Client s3Client = clientProvider.getClient(reportingParentProvider.getParent());
        String key = bucketPrefix + "/" + attachmentId;
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .build(),
                RequestBody.fromBytes(content)
        );
    }

    @Override
    public byte[] getAttachmentContent(String attachmentId) throws Exception {
        S3Client s3Client = clientProvider.getClient(reportingParentProvider.getParent());
        String key = bucketPrefix + "/" + attachmentId;
        try (ResponseInputStream<GetObjectResponse> stream =
                     s3Client.getObject(
                             GetObjectRequest.builder()
                                     .bucket(bucketName)
                                     .key(key)
                                     .build())) {
            return stream.readAllBytes();
        }
    }
}
