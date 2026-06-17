package team.syndicate.secret.manager;

import java.util.Optional;

public interface IChefSecretManager {
    Optional<String> getSecret(String identifier);

    void saveSecret(String identifier, String value);

    void deleteSecret(String identifier);

    boolean exists(String identifier);
}
