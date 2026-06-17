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

package team.syndicate.reporting.storage.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import team.syndicate.entity.db.parent.Parent;
import team.syndicate.reporting.client.IClientProvider;
import team.syndicate.reporting.exception.MailClientError;

/**
 * @author Serhii Akhmetshin
 * Created: 03/07/2025
 */
@Service
public class S3MailLoader {

    private final IClientProvider<S3Client> clientProvider;

    @Autowired
    public S3MailLoader(IClientProvider<S3Client> clientProvider) {
        this.clientProvider = clientProvider;
    }

    public byte[] loadMail(Parent parent, String bucket, String key) {
        S3Client s3Client = clientProvider.getClient(parent);
        try (ResponseInputStream<GetObjectResponse> stream = s3Client.getObject(
                GetObjectRequest.builder().bucket(bucket).key(key).build())) {
            return stream.readAllBytes();
        } catch (Exception e) {
            throw new MailClientError("Failed to get e-mail object from S3: " + e.getMessage(), e);
        }
    }
}