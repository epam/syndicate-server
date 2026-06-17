package team.syndicate.chef.service;

import io.maestro3.chef.service.ITenantProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.management.service.ITenantService;

import java.util.Optional;

@Service
public class TenantProvider implements ITenantProvider {
    private final ITenantService tenantService;

    @Autowired
    public TenantProvider(ITenantService tenantService) {
        this.tenantService = tenantService;
    }

    @Override
    public String getTenantAlias(String tenantName) {
        Optional<Tenant> tenantOpt = tenantService.findByName(tenantName);
        return tenantOpt.map(Tenant::getDisplayName).orElse("");
    }
}
