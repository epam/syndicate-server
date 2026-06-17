package team.syndicate.chef.dao;


import io.maestro3.chef.model.TenantChefConfiguration;

public interface IChefTenantConfigDao {
    TenantChefConfiguration find(String tenant, String region);
}
