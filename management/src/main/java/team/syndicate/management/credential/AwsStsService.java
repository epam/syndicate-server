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

package team.syndicate.management.credential;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.services.sts.StsClient;
import team.syndicate.entity.db.parent.Parent;
import team.syndicate.management.exception.api.ServerException;
import team.syndicate.secret.credential.ICredentialsResolver;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Service
public class AwsStsService {

    private final ICredentialsResolver<AwsCredentialsProvider> credentialsResolver;
    private final Cache<String, StsClient> clientCache = CacheBuilder.newBuilder()
            .maximumSize(10)
            .expireAfterWrite(2, TimeUnit.HOURS)
            .build();

    @Autowired
    public AwsStsService(@Qualifier("independentCredentialsProvider")
                         ICredentialsResolver<AwsCredentialsProvider> credentialsResolver) {
        this.credentialsResolver = credentialsResolver;
    }

    public StsClient getClient(final Parent parent) {
        try {
            return clientCache.get(parent.getParentId(), () -> StsClient.builder()
                    .credentialsProvider(credentialsResolver.getCredentials(parent))
                    .build());
        } catch (ExecutionException e) {
            throw new ServerException("Failed to get STS client", e);
        }
    }
}
