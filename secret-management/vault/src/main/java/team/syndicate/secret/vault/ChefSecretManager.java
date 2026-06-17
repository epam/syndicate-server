package team.syndicate.secret.vault;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.vault.core.VaultTemplate;
import team.syndicate.secret.manager.IChefSecretManager;

import java.util.Optional;

@Service
public class ChefSecretManager extends BaseSecretManager<ChefSecretManager.ChefSecret> implements IChefSecretManager {
    private static final String CHEF_SECRET_IDENTIFIER_PATTERN = "chef.%s";

    @Autowired
    public ChefSecretManager(@Value("${vault.kv.engine.path}") String secretEnginePath,
                             VaultTemplate vaultTemplate) {
        super(ChefSecret.class, secretEnginePath, vaultTemplate);
    }

    @Override
    public Optional<String> getSecret(String identifier) {
        return super.get(CHEF_SECRET_IDENTIFIER_PATTERN.formatted(identifier))
                .map(ChefSecret::getData);
    }

    @Override
    public void saveSecret(String identifier, String value) {
        create(CHEF_SECRET_IDENTIFIER_PATTERN.formatted(identifier), new ChefSecret(value));
    }

    @Override
    public void deleteSecret(String identifier) {
        delete(CHEF_SECRET_IDENTIFIER_PATTERN.formatted(identifier));
    }

    @Override
    public boolean exists(String identifier) {
        return getSecret(identifier).isPresent();
    }

    public static final class ChefSecret {
        private String data;

        public ChefSecret() {}
        public ChefSecret(String data) {
            this.data = data;
        }
        public String getData() {
            return data;
        }
        public void setData(String data) {
            this.data = data;
        }
    }
}
