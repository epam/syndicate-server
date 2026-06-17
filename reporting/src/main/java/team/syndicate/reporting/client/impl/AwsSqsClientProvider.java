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
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import team.syndicate.entity.db.parent.Parent;
import team.syndicate.reporting.client.AbstractAwsClientProvider;
import team.syndicate.secret.credential.ICredentialsResolver;

/**
 * @author Serhii Akhmetshin
 * Created: 03/07/2025
 */
@Service
public class AwsSqsClientProvider extends AbstractAwsClientProvider<SqsAsyncClient> {

    @Autowired
    public AwsSqsClientProvider(ICredentialsResolver<AwsCredentialsProvider> credentialsResolver) {
        super(credentialsResolver);
    }

    public SqsAsyncClient getClient(Parent parent) {
        final String region = (String) parent.getMeta().get(Parent.Fields.REGION);
        return getClient(parent, credentials ->
                SqsAsyncClient.builder()
                        .credentialsProvider(credentials)
                        .region(Region.of(region))
                        .build()
        );
    }
}
