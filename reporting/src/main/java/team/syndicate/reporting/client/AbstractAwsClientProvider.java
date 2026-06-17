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

package team.syndicate.reporting.client;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.springframework.beans.factory.DisposableBean;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.awscore.AwsClient;
import team.syndicate.entity.db.parent.Parent;
import team.syndicate.secret.credential.ICredentialsResolver;

import java.util.function.Function;

/**
 * Generic abstract AWS client provider
 */
public abstract class AbstractAwsClientProvider<T extends AwsClient> implements DisposableBean, IClientProvider<T> {

    protected final Cache<String, T> clientCache = CacheBuilder.newBuilder()
            .maximumSize(5)
            .build();

    protected final ICredentialsResolver<AwsCredentialsProvider> credentialsResolver;

    protected AbstractAwsClientProvider(ICredentialsResolver<AwsCredentialsProvider> credentialsResolver) {
        this.credentialsResolver = credentialsResolver;
    }

    protected T getClient(Parent parent, Function<AwsCredentialsProvider, T> clientBuilder) {
        final String region = (String) parent.getMeta().get(Parent.Fields.REGION);
        try {
            return clientCache.get(parent.getParentId(), () ->
                    clientBuilder.apply(credentialsResolver.getCredentials(parent)));
        } catch (Exception e) {
            throw new RuntimeException("Failed to get AWS client: " + e.getMessage(), e);
        }
    }

    @Override
    public void destroy() {
        clientCache.asMap().values().forEach(c -> {
            try {
                c.close();
            } catch (Exception ignored) {
            }
        });
    }
}
