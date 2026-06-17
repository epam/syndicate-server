package team.syndicate.secret.vault;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.vault.core.VaultTemplate;
import team.syndicate.secret.manager.IRabbitMqSecretManager;

import java.util.Optional;

@Service
public class RabbitMqSecretManager extends BaseSecretManager<RabbitMqSecretManager.RabbitConSecret> implements IRabbitMqSecretManager {
    private static final String RABBIT_SECRET_IDENTIFIER_PATTERN = "rabbit.%s";

    @Autowired
    public RabbitMqSecretManager(@Value("${vault.kv.engine.path}") String secretEnginePath,
                                 VaultTemplate vaultTemplate) {
        super(RabbitConSecret.class, secretEnginePath, vaultTemplate);
    }

    @Override
    public Optional<String> getSecret(String identifier) {
        return super.get(RABBIT_SECRET_IDENTIFIER_PATTERN.formatted(identifier))
                .map(RabbitConSecret::getData);
    }

    public static final class RabbitConSecret {
        private String data;

        public String getData() {
            return data;
        }
    }
}
