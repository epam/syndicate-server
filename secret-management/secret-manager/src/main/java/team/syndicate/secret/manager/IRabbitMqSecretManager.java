package team.syndicate.secret.manager;

import java.util.Optional;

public interface IRabbitMqSecretManager {

    Optional<String> getSecret(String identifier);
}
