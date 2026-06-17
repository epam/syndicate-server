package team.syndicate.chef.service;

import io.maestro3.chef.service.ISecretsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.secret.manager.IChefSecretManager;

@Service
public class ChefSecretService implements ISecretsService {

    private final IChefSecretManager chefSecretManager;

    @Autowired
    public ChefSecretService(IChefSecretManager chefSecretManager) {
        this.chefSecretManager = chefSecretManager;
    }

    @Override
    public String getSecretValue(String secretKey) {
        return chefSecretManager.getSecret(secretKey).orElse(null);
    }

    @Override
    public void saveSecret(String secretKey, String secretValue) {
        if (secretKey == null || secretValue == null) {
            throw new IllegalArgumentException("Secret key and value must not be null");
        }
        chefSecretManager.saveSecret(secretKey, secretValue);
    }

    @Override
    public void deleteSecret(String secretKey) {
        chefSecretManager.deleteSecret(secretKey);
    }

    @Override
    public boolean exists(String secretKey) {
        return chefSecretManager.exists(secretKey);
    }
}
