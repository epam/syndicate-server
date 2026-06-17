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

package team.syndicate.integration.configuration;

import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.PropertySource;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import team.syndicate.management.model.RabbitMqConnectionContext;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Configuration
@PropertySource("classpath:rabbitmq.properties")
@EnableRabbit
@ComponentScan(basePackages = {"team.syndicate.integration.component.amqp",
        "team.syndicate.integration.factory",
        "team.syndicate.integration.service"})
public class RabbitMqConfiguration {

    @Bean("syncApiQueue")
    Queue syncApiQueue(@Value("${rabbitmq.sync.queue}") String queueName) {
        return new Queue(queueName);
    }

    @Bean("asyncApiQueue")
    Queue asyncApiQueue(@Value("${rabbitmq.async.queue}") String queueName) {
        return new Queue(queueName);
    }

    @Bean("syncAdminQueue")
    Queue syncAdminQueue(@Value("${rabbitmq.admin.sync.queue}") String queueName) {
        return new Queue(queueName);
    }

    @Bean("asyncAdminQueue")
    Queue asyncAdminQueue(@Value("${rabbitmq.admin.async.queue}") String queueName) {
        return new Queue(queueName);
    }

    @Bean("apiExchange")
    DirectExchange apiExchange(@Value("${rabbitmq.api.exchange}") String apiExchange) {
        return new DirectExchange(apiExchange);
    }

    @Bean("adminExchange")
    DirectExchange adminExchange(@Value("${rabbitmq.admin.exchange}") String adminExchange) {
        return new DirectExchange(adminExchange);
    }

    @Bean("syncApiQueueBinding")
    Binding syncApiQueueBinding(@Qualifier("syncApiQueue") Queue syncApiQueue,
                                @Qualifier("apiExchange") DirectExchange apiExchange) {
        return BindingBuilder.bind(syncApiQueue).to(apiExchange).withQueueName();
    }

    @Bean("asyncApiQueueBinding")
    Binding asyncApiQueueBinding(@Qualifier("asyncApiQueue") Queue asyncApiQueue,
                                 @Qualifier("apiExchange") DirectExchange apiExchange) {
        return BindingBuilder.bind(asyncApiQueue).to(apiExchange).withQueueName();
    }

    @Bean("syncAdminQueueBinding")
    Binding syncAdminQueueBinding(@Qualifier("syncAdminQueue") Queue syncAdminQueue,
                                  @Qualifier("adminExchange") DirectExchange adminExchange) {
        return BindingBuilder.bind(syncAdminQueue).to(adminExchange).withQueueName();
    }

    @Bean("asyncAdminQueueBinding")
    Binding asyncAdminQueueBinding(@Qualifier("asyncAdminQueue") Queue asyncAdminQueue,
                                   @Qualifier("adminExchange") DirectExchange adminExchange) {
        return BindingBuilder.bind(asyncAdminQueue).to(adminExchange).withQueueName();
    }

    @Bean
    Executor connectionFactoryExecutor(@Value("${rabbit.factory.threads.pool.size}") int poolSize) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(poolSize);
        executor.setMaxPoolSize(poolSize);
        executor.setThreadFactory(Executors.defaultThreadFactory());
        return executor;
    }

    @Bean("connectionContext")
    RabbitMqConnectionContext connectionContext(@Value("${rabbitmq.ssl.enabled}") boolean sslEnabled,
                                                @Value("${rabbitmq.host}") String host,
                                                @Value("${rabbitmq.port}") int port,
                                                @Value("${rabbitmq.username}") String username,
                                                @Value("${rabbitmq.password}") String password,
                                                @Value("${rabbitmq.vhost}") String virtualHost) {
        return new RabbitMqConnectionContext(sslEnabled, virtualHost, host, port, username, password);
    }

    @Bean("connectionFactory")
    @Primary
    ConnectionFactory connectionsFactory(@Qualifier("connectionFactoryExecutor") Executor executor,
                                         RabbitMqConnectionContext connectionContext) {
        CachingConnectionFactory connectionFactory = new CachingConnectionFactory();
        final String uri = connectionContext.buildUri();
        try {
            connectionFactory.setUri(uri);
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
        connectionFactory.setVirtualHost(connectionContext.virtualHost());
        connectionFactory.setExecutor(executor);

        return connectionFactory;
    }

    @Bean("apiListenerContainer")
    SimpleRabbitListenerContainerFactory apiListenerContainer(ConnectionFactory connectionFactory,
                                                              @Value("${rabbit.concurrent.consumers.min}") int minConcurrentConsumers,
                                                              @Value("${rabbit.concurrent.consumers.max}") int maxConcurrentConsumers,
                                                              @Value("${rabbit.prefetch.count}") int prefetchCount,
                                                              @Value("${rabbit.consecutive.active.trigger}") int consecutiveActiveTrigger,
                                                              @Value("${rabbit.consecutive.idle.trigger}") int consecutiveIdleTrigger,
                                                              @Value("${rabbit.start.consumer.min.interval}") long startConsumerMinInterval,
                                                              @Value("${rabbit.stop.consumer.min.interval}") long stopConsumerMinInterval) {
        return buildListenerContainerFactory(connectionFactory, minConcurrentConsumers, maxConcurrentConsumers,
                prefetchCount, consecutiveActiveTrigger, consecutiveIdleTrigger, startConsumerMinInterval, stopConsumerMinInterval);
    }

    @Bean("adminListenerContainer")
    SimpleRabbitListenerContainerFactory adminListenerContainer(ConnectionFactory connectionFactory,
                                                                @Value("${rabbit.concurrent.consumers.min}") int minConcurrentConsumers,
                                                                @Value("${rabbit.concurrent.consumers.max}") int maxConcurrentConsumers,
                                                                @Value("${rabbit.prefetch.count}") int prefetchCount,
                                                                @Value("${rabbit.consecutive.active.trigger}") int consecutiveActiveTrigger,
                                                                @Value("${rabbit.consecutive.idle.trigger}") int consecutiveIdleTrigger,
                                                                @Value("${rabbit.start.consumer.min.interval}") long startConsumerMinInterval,
                                                                @Value("${rabbit.stop.consumer.min.interval}") long stopConsumerMinInterval) {
        return buildListenerContainerFactory(connectionFactory, minConcurrentConsumers, maxConcurrentConsumers,
                prefetchCount, consecutiveActiveTrigger, consecutiveIdleTrigger, startConsumerMinInterval, stopConsumerMinInterval);
    }

    private static SimpleRabbitListenerContainerFactory buildListenerContainerFactory(ConnectionFactory connectionFactory,
                                                                                      int minConcurrentConsumers,
                                                                                      int maxConcurrentConsumers,
                                                                                      int prefetchCount,
                                                                                      int consecutiveActiveTrigger,
                                                                                      int consecutiveIdleTrigger,
                                                                                      long startConsumerMinInterval,
                                                                                      long stopConsumerMinInterval) {
        SimpleRabbitListenerContainerFactory container = new SimpleRabbitListenerContainerFactory();
        container.setConnectionFactory(connectionFactory);
        container.setAcknowledgeMode(AcknowledgeMode.AUTO);
        container.setConcurrentConsumers(minConcurrentConsumers);
        container.setMaxConcurrentConsumers(maxConcurrentConsumers);
        container.setDefaultRequeueRejected(false);
        container.setBatchSize(1);
        container.setPrefetchCount(prefetchCount);
        container.setConsecutiveActiveTrigger(consecutiveActiveTrigger);
        container.setConsecutiveIdleTrigger(consecutiveIdleTrigger);
        container.setStartConsumerMinInterval(startConsumerMinInterval);
        container.setStopConsumerMinInterval(stopConsumerMinInterval);
        container.setAutoStartup(true);
        return container;
    }
}
