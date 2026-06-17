package team.syndicate.chef.service;

import io.maestro3.chef.model.TenantChefConfiguration;
import io.maestro3.chef.service.IChefTenantConfigProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.chef.dao.IChefTenantConfigDao;

@Service
public class ChefTenantConfigProvider implements IChefTenantConfigProvider {
    private final IChefTenantConfigDao chefTenantConfigDao;

    @Autowired
    public ChefTenantConfigProvider(IChefTenantConfigDao chefTenantConfigDao) {
        this.chefTenantConfigDao = chefTenantConfigDao;
    }

    @Override
    public TenantChefConfiguration getConfig(String tenant, String region) {
        return chefTenantConfigDao.find(tenant, region);
    }
}
