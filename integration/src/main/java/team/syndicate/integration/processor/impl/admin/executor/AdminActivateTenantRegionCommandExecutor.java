/*
 * Copyright 2026 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package team.syndicate.integration.processor.impl.admin.executor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.admin.AdminCommandResponse;
import team.syndicate.integration.processor.impl.admin.action.AdminActionType;
import team.syndicate.integration.processor.impl.admin.command.AdminActivateTenantRegionCommand;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ITenantService;

import java.util.List;

@Component
public class AdminActivateTenantRegionCommandExecutor extends AbstractAdminCommandExecutor<AdminActivateTenantRegionCommand, Void> {

    private final ITenantService tenantService;
    private final IRegionService regionService;

    @Autowired
    public AdminActivateTenantRegionCommandExecutor(ITenantService tenantService, IRegionService regionService) {
        super(AdminActivateTenantRegionCommand.class);
        this.tenantService = tenantService;
        this.regionService = regionService;
    }

    @Override
    protected AdminCommandResponse<Void> doExecute(AdminActivateTenantRegionCommand command, RequestContext requestContext) {
        String tenantName = command.getTenantDisplayName();
        String regionName = command.getRegionName();
        Tenant tenant = tenantService.findByName(tenantName)
                .orElseThrow(() -> ResourceNotFoundException.tenant(tenantName));
        if (tenant.getRegionNames().contains(regionName)) {
            throw new BadRequestException(String.format("Region %s is already activated for tenant %s", regionName, tenantName));
        }

        Region region = regionService.findByName(regionName)
                .orElseThrow(() -> ResourceNotFoundException.region(regionName));
        List<Region> tenantRegions = tenant.getRegions();
        tenantRegions.add(region);
        tenantService.updateTenantRegions(tenant, tenantRegions);
        return AdminCommandResponse.success(String.format("Region %s has been successfully activated in tenant %s", regionName, tenantName));
    }

    @Override
    public AdminActionType getType() {
        return AdminActionType.PRIVATE_TENANT_ACTIVATE_REGION;
    }

    @Override
    public void validate(AdminActivateTenantRegionCommand command) {
        BadRequestException.checkNotBlank(command.getTenantDisplayName(), "tenant");
        BadRequestException.checkNotBlank(command.getRegionName(), "region");
    }
}
