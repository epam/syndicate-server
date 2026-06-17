package team.syndicate.integration.service;

import team.syndicate.integration.model.RabbitMqConnectionInformation;
import team.syndicate.integration.model.RabbitMqDynamicIntegration;

import java.util.List;

/**
 * @author Serhii Akhmetshin
 * Created: 16/04/2026
 */
public interface IRabbitMqDynamicIntegrationService {
    List<RabbitMqDynamicIntegration> getAllIntegrations();

    RabbitMqConnectionInformation resolveConnectionInformation(String integrationName);

    RabbitMqConnectionInformation getConnectionInformation(String connectionKey);
}
