package team.syndicate.integration.factory;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.listener.MethodRabbitListenerEndpoint;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.support.MessageHandlerMethodFactory;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import team.syndicate.integration.component.amqp.impl.RabbitMqApiMessageReceiver;
import team.syndicate.integration.model.RabbitMqConnectionInformation;
import team.syndicate.integration.model.RabbitMqDynamicIntegration;
import team.syndicate.integration.service.IRabbitMqDynamicIntegrationService;
import team.syndicate.management.model.RabbitMqConnectionContext;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author Serhii Akhmetshin
 * Created: 16/04/2026
 */
@Service
public class RabbitMqApiDynamicIntegrationFactory {
    private static final Logger LOG = LoggerFactory.getLogger(RabbitMqApiDynamicIntegrationFactory.class);

    private static final String RABBIT_RECEIVERS_GROUP = "rabbitDynamicReceivers";

    private final IRabbitMqDynamicIntegrationService rabbitMqDynamicIntegrationService;
    private final RabbitMqApiMessageReceiver rabbitMqApiMessageReceiver;
    private final RabbitListenerEndpointRegistry rabbitListenerEndpointRegistry;
    private final ConfigurableListableBeanFactory beanFactory;
    private final MessageHandlerMethodFactory messageHandlerMethodFactory;
    private final Executor defaultConnectionFactoryExecutor;
    private final int minConcurrentConsumers;
    private final int maxConcurrentConsumers;
    private final int prefetchCount;
    private final int consecutiveActiveTrigger;
    private final int consecutiveIdleTrigger;
    private final long startConsumerMinInterval;
    private final long stopConsumerMinInterval;
    private final Map<String, Executor> executors = new ConcurrentHashMap<>();
    private final AtomicBoolean initialized = new AtomicBoolean(false);

    @Autowired
    public RabbitMqApiDynamicIntegrationFactory(IRabbitMqDynamicIntegrationService rabbitMqDynamicIntegrationService, RabbitMqApiMessageReceiver rabbitMqApiMessageReceiver,
                                                RabbitListenerEndpointRegistry rabbitListenerEndpointRegistry,
                                                ConfigurableListableBeanFactory beanFactory,
                                                @Qualifier("integrationMessageHandlerMethodFactory") MessageHandlerMethodFactory messageHandlerMethodFactory,
                                                @Qualifier("connectionFactoryExecutor") Executor defaultConnectionFactoryExecutor,
                                                @Value("${rabbit.concurrent.consumers.min}") int minConcurrentConsumers,
                                                @Value("${rabbit.concurrent.consumers.max}") int maxConcurrentConsumers,
                                                @Value("${rabbit.prefetch.count}") int prefetchCount,
                                                @Value("${rabbit.consecutive.active.trigger}") int consecutiveActiveTrigger,
                                                @Value("${rabbit.consecutive.idle.trigger}") int consecutiveIdleTrigger,
                                                @Value("${rabbit.start.consumer.min.interval}") long startConsumerMinInterval,
                                                @Value("${rabbit.stop.consumer.min.interval}") long stopConsumerMinInterval) {
        this.rabbitMqDynamicIntegrationService = rabbitMqDynamicIntegrationService;
        this.rabbitMqApiMessageReceiver = rabbitMqApiMessageReceiver;
        this.rabbitListenerEndpointRegistry = rabbitListenerEndpointRegistry;
        this.beanFactory = beanFactory;
        this.messageHandlerMethodFactory = messageHandlerMethodFactory;
        this.defaultConnectionFactoryExecutor = defaultConnectionFactoryExecutor;
        this.minConcurrentConsumers = minConcurrentConsumers;
        this.maxConcurrentConsumers = maxConcurrentConsumers;
        this.prefetchCount = prefetchCount;
        this.consecutiveActiveTrigger = consecutiveActiveTrigger;
        this.consecutiveIdleTrigger = consecutiveIdleTrigger;
        this.startConsumerMinInterval = startConsumerMinInterval;
        this.stopConsumerMinInterval = stopConsumerMinInterval;
    }

    @EventListener(ContextRefreshedEvent.class)
    public void initAdditionalConnections() {
        if (!initialized.compareAndSet(false, true)) {
            return;
        }
        LOG.info("Initializing dynamic RabbitMQ integrations...");
        List<RabbitMqDynamicIntegration> integrations = rabbitMqDynamicIntegrationService.getAllIntegrations();
        for (RabbitMqDynamicIntegration integration : integrations) {
            initialize(integration);
        }
        LOG.info("Dynamic RabbitMQ integrations initialized: count={}", integrations.size());
    }

    private void initialize(RabbitMqDynamicIntegration integration) {
        RabbitMqConnectionInformation connectionInformation = rabbitMqDynamicIntegrationService
                .getConnectionInformation(integration.getConnectionKey());

        String integrationName = integration.getName();
        String virtualHost = connectionInformation.getVirtualHost();

        Executor executor = resolveExecutor(integration);
        ConnectionFactory connectionFactory = createConnectionFactory(connectionInformation, virtualHost, executor);
        RabbitAdmin rabbitAdmin = createRabbitAdmin(connectionFactory);

        Queue syncQueue = new Queue(integration.getSyncQueue());
        Queue asyncQueue = new Queue(integration.getAsyncQueue());
        DirectExchange apiExchange = new DirectExchange(integration.getApiExchange());
        Binding syncBinding = BindingBuilder.bind(syncQueue).to(apiExchange).withQueueName();
        Binding asyncBinding = BindingBuilder.bind(asyncQueue).to(apiExchange).withQueueName();

        rabbitAdmin.declareExchange(apiExchange);
        rabbitAdmin.declareQueue(syncQueue);
        rabbitAdmin.declareQueue(asyncQueue);
        rabbitAdmin.declareBinding(syncBinding);
        rabbitAdmin.declareBinding(asyncBinding);

        registerSingleton(singletonName(integrationName, "connectionFactory"), connectionFactory);
        registerSingleton(singletonName(integrationName, "rabbitAdmin"), rabbitAdmin);
        registerSingleton(singletonName(integrationName, "syncQueue"), syncQueue);
        registerSingleton(singletonName(integrationName, "asyncQueue"), asyncQueue);
        registerSingleton(singletonName(integrationName, "exchange"), apiExchange);
        registerSingleton(singletonName(integrationName, "syncBinding"), syncBinding);
        registerSingleton(singletonName(integrationName, "asyncBinding"), asyncBinding);

        SimpleRabbitListenerContainerFactory containerFactory = createContainerFactory(connectionFactory);
        registerSingleton(singletonName(integrationName, "containerFactory"), containerFactory);

        registerEndpoint("api/sync/", "receiveSyncMessage", integration,
                rabbitMqApiMessageReceiver, containerFactory, syncQueue);
        registerEndpoint("api/async/", "receiveAsyncMessage", integration,
                rabbitMqApiMessageReceiver, containerFactory, asyncQueue);

        LOG.info("Integration '{}' ready: vhost={}, exchange={}, syncQueue={}, asyncQueue={}",
                integrationName, virtualHost, integration.getApiExchange(),
                integration.getSyncQueue(), integration.getAsyncQueue());
    }

    private Executor resolveExecutor(RabbitMqDynamicIntegration integration) {
        if (integration.getThreadPoolSize() <= 0) {
            return defaultConnectionFactoryExecutor;
        }
        return executors.computeIfAbsent(integration.getName(), key -> {
            LOG.info("Creating ThreadPoolTaskExecutor for integration: {} with pool size {}", key, integration.getThreadPoolSize());
            ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
            executor.setThreadNamePrefix("rabbit-dynamic-" + sanitize(key) + "-");
            executor.setCorePoolSize(integration.getThreadPoolSize());
            executor.setMaxPoolSize(integration.getThreadPoolSize());
            executor.setQueueCapacity(0);
            executor.setThreadFactory(Executors.defaultThreadFactory());
            executor.initialize();
            registerSingleton(singletonName(integration.getName(), "executor"), executor);
            return executor;
        });
    }

    private ConnectionFactory createConnectionFactory(RabbitMqConnectionInformation connectionInformation,
                                                      String virtualHost,
                                                      Executor executor) {
        RabbitMqConnectionContext connectionContext = new RabbitMqConnectionContext(
                connectionInformation.isSslEnabled(),
                virtualHost,
                connectionInformation.getHost(),
                connectionInformation.getPort(),
                connectionInformation.getUsername(),
                connectionInformation.getPassword()
        );

        CachingConnectionFactory connectionFactory = new CachingConnectionFactory();
        try {
            connectionFactory.setUri(connectionContext.buildUri());
        } catch (Exception e) {
            LOG.error("Failed to configure RabbitMQ connection for virtual host: {}", virtualHost, e);
            throw new IllegalArgumentException("Failed to configure RabbitMQ connection for virtual host: " + virtualHost, e);
        }
        connectionFactory.setVirtualHost(connectionContext.virtualHost());
        connectionFactory.setExecutor(executor);
        return connectionFactory;
    }

    private RabbitAdmin createRabbitAdmin(ConnectionFactory connectionFactory) {
        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
        rabbitAdmin.setAutoStartup(true);
        rabbitAdmin.initialize();
        return rabbitAdmin;
    }

    private SimpleRabbitListenerContainerFactory createContainerFactory(ConnectionFactory connectionFactory) {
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

    private void registerEndpoint(String idPrefix, String methodName, RabbitMqDynamicIntegration integration, RabbitMqApiMessageReceiver receiver, SimpleRabbitListenerContainerFactory containerFactory, Queue asyncQueue) {
        String endpointId = idPrefix + sanitize(integration.getName());
        MethodRabbitListenerEndpoint endpoint = new MethodRabbitListenerEndpoint();
        endpoint.setId(endpointId);
        endpoint.setGroup(RABBIT_RECEIVERS_GROUP);
        endpoint.setBean(receiver);
        endpoint.setMethod(findMethod(methodName));
        endpoint.setQueues(asyncQueue);
        endpoint.setBeanFactory(beanFactory);
        endpoint.setMessageHandlerMethodFactory(messageHandlerMethodFactory);

        rabbitListenerEndpointRegistry.registerListenerContainer(endpoint, containerFactory, true);
    }

    private Method findMethod(String methodName) {
        try {
            return RabbitMqApiMessageReceiver.class.getMethod(methodName, String.class, Map.class, Message.class);
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("Failed to find RabbitMqApiMessageReceiver method: " + methodName, e);
        }
    }

    private void registerSingleton(String beanName, Object bean) {
        if (!beanFactory.containsSingleton(beanName)) {
            beanFactory.registerSingleton(beanName, bean);
        }
    }

    private String singletonName(String integrationName, String suffix) {
        return "rabbitDynamic." + sanitize(integrationName) + "." + suffix;
    }

    private String sanitize(String value) {
        return Objects.requireNonNull(value, "Integration name must not be null")
                .replaceAll("[^A-Za-z0-9._-]", "_");
    }
}
