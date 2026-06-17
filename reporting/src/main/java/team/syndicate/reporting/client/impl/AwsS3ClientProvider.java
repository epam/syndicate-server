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

package team.syndicate.reporting.client.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.LegacyMd5Plugin;
import software.amazon.awssdk.services.s3.S3Client;
import team.syndicate.entity.db.parent.Parent;
import team.syndicate.reporting.client.AbstractAwsClientProvider;
import team.syndicate.secret.credential.ICredentialsResolver;

/**
 * @author Serhii Akhmetshin
 * Created: 03/07/2025
 */
@Service
public class AwsS3ClientProvider extends AbstractAwsClientProvider<S3Client> {

    @Autowired
    public AwsS3ClientProvider(ICredentialsResolver<AwsCredentialsProvider> credentialsResolver) {
        super(credentialsResolver);
    }

    public S3Client getClient(Parent parent) {
        final String region = (String) parent.getMeta().get(Parent.Fields.REGION);
        return getClient(parent, credentials ->
                S3Client.builder()
                        .credentialsProvider(credentials)
                        .region(Region.of(region))
                        .addPlugin(LegacyMd5Plugin.create())
                        .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
                        .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
                        .build()
        );
    }
}
