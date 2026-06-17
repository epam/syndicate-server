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

package team.syndicate.core.configuration;

import com.microsoft.bot.connector.authentication.MicrosoftAppCredentials;
import io.awspring.cloud.sqs.config.SqsMessageListenerContainerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.auth.credentials.InstanceProfileCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import team.syndicate.core.annotation.SyndiEnabled;
import team.syndicate.utils.StringUtils;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;

/**
 * @author Serhii Akhmetshin
 * Created: 20/05/2024
 */

@Configuration
@EnableAsync
@PropertySource("classpath:ai.properties")
@SyndiEnabled
@Import(AiBeanScanner.class)
public class AiConfiguration {
    private static final Logger LOG = LoggerFactory.getLogger(AiConfiguration.class);
    public static final String ASYNC_EXECUTOR = "aiAsyncExecutor";

    @Bean(ASYNC_EXECUTOR)
    public Executor botAdapterThreadTaskExecutor(@Value("${ai.ticket.thread.core.pool.size:2}") int corePoolSize,
                                                 @Value("${ai.ticket.thread.max.pool.size:50}") int maxPoolSize) {
        final ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setThreadNamePrefix("AiExecutor-");
        executor.initialize();
        return executor;
    }

    @Bean
    public SqsAsyncClient amazonSQSAsync(@Value("${aws.sqs.access:}") String access,
                                         @Value("${aws.sqs.secret:}") String secret,
                                         @Value("${aws.sqs.session:}") String session,
                                         @Value("${aws.sqs.bot.queue.name}") String queueName,
                                         @Value("${aws.sqs.region:eu-central-1}") String region) throws ExecutionException, InterruptedException {
        AwsCredentialsProvider provider;
        if (StringUtils.isNotBlank(access)) {
            if (StringUtils.isBlank(session)) {
                LOG.info("Initialized SQS client with access credentials");
                provider = StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(access, secret));
            } else {
                LOG.info("Initialized SQS client with session credentials");
                provider = StaticCredentialsProvider.create(
                        AwsSessionCredentials.create(access, secret, session));
            }
        } else {
            LOG.info("Initialized SQS client with instance profile");
            provider = InstanceProfileCredentialsProvider.create();
        }
        return SqsAsyncClient.builder()
                .credentialsProvider(provider)
                .region(Region.of(region))
                .build();
    }

    @Bean("syndiSqsListenerFactory")
    public SqsMessageListenerContainerFactory<Object> syndiSqsListenerFactory(
            SqsAsyncClient asyncClient) {
        SqsMessageListenerContainerFactory<Object> factory = new SqsMessageListenerContainerFactory<>();
        factory.setSqsAsyncClient(asyncClient);
        return factory;
    }

    @Bean
    public MicrosoftAppCredentials botCredentials(@Value("${ms.teams.bot.app.id}") String appId,
                                                  @Value("${ms.teams.bot.app.secret}") String appPass,
                                                  @Value("${ms.teams.bot.tenant.source:}") String botTenantId) {
        if (StringUtils.isNotBlank(botTenantId)) {
            return new MicrosoftAppCredentials(appId, appPass, botTenantId);
        } else {
            return new MicrosoftAppCredentials(appId, appPass);
        }

    }
}
