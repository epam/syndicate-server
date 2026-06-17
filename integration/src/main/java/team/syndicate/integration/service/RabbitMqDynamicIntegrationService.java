package team.syndicate.integration.service;

import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.integration.model.RabbitMqConnectionInformation;
import team.syndicate.integration.model.RabbitMqDynamicIntegration;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.secret.manager.IRabbitMqSecretManager;
import team.syndicate.utils.JsonUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * @author Serhii Akhmetshin
 * Created: 16/04/2026
 */
@Service
public class RabbitMqDynamicIntegrationService implements IRabbitMqDynamicIntegrationService {

    private static final TypeReference<List<RabbitMqDynamicIntegration>> REF = new TypeReference<>() {};

    private final ISettingService settingService;
    private final IRabbitMqSecretManager rabbitMqSecretManager;

    @Autowired
    public RabbitMqDynamicIntegrationService(ISettingService settingService, IRabbitMqSecretManager rabbitMqSecretManager) {
        this.settingService = settingService;
        this.rabbitMqSecretManager = rabbitMqSecretManager;
    }

    @Override
    public List<RabbitMqDynamicIntegration> getAllIntegrations() {
        Optional<List<RabbitMqDynamicIntegration>> integrations = settingService.getValue(
                SettingConstants.INTEGRATION_RABBIT_SDK_INCOMING_POINTS, REF);
        if (integrations.isEmpty()) {
            return List.of();
        }
        List<RabbitMqDynamicIntegration> rabbitMqDynamicIntegrations = integrations.get();
        validateIntegrations(rabbitMqDynamicIntegrations);
        return rabbitMqDynamicIntegrations;
    }

    @Override
    public RabbitMqConnectionInformation resolveConnectionInformation(String integrationName) {
        Optional<List<RabbitMqDynamicIntegration>> integrations = settingService.getValue(
                SettingConstants.INTEGRATION_RABBIT_SDK_INCOMING_POINTS, REF);
        if (integrations.isEmpty()) {
            throw new IllegalArgumentException("Integrations setting is not configured");
        }
        List<RabbitMqDynamicIntegration> rabbitMqDynamicIntegrations = integrations.get();
        RabbitMqDynamicIntegration rabbitMqDynamicIntegration = rabbitMqDynamicIntegrations.stream()
                .filter(r -> Objects.equals(r.getName(), integrationName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Integration with name %s is not configured".formatted(integrationName)));
        String connectionKey = rabbitMqDynamicIntegration.getConnectionKey();
        return getConnectionInformation(connectionKey);
    }

    @Override
    public RabbitMqConnectionInformation getConnectionInformation(String connectionKey) {
        Optional<String> secret = rabbitMqSecretManager.getSecret(connectionKey);
        String paramsJson = secret.orElseThrow(() -> new IllegalArgumentException(("Failed to retrieve RabbitMQ " +
                "connection information for key: %s").formatted(connectionKey)));
        return JsonUtils.parseJson(paramsJson, RabbitMqConnectionInformation.class);
    }

    private void validateIntegrations(List<RabbitMqDynamicIntegration> rabbitMqDynamicIntegrations) {
        if (rabbitMqDynamicIntegrations == null) {
            throw new IllegalArgumentException("Integrations list must not be null");
        }
        Set<String> names = new HashSet<>();
        for (RabbitMqDynamicIntegration integration : rabbitMqDynamicIntegrations) {
            String name = integration.getName();
            if (name == null) {
                throw new IllegalArgumentException("Integration name must not be null");
            }
            if (!names.add(name)) {
                throw new IllegalArgumentException("Duplicate integration name found: " + name);
            }
        }
    }
}
