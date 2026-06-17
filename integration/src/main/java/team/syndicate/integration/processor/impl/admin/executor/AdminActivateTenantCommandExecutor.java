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
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.admin.AdminCommandResponse;
import team.syndicate.integration.processor.impl.admin.action.AdminActionType;
import team.syndicate.integration.processor.impl.admin.command.AdminActivateTenantCommand;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.service.ICustomerService;
import team.syndicate.management.service.ITenantService;

import java.net.HttpURLConnection;
import java.util.Optional;

@Component
public class AdminActivateTenantCommandExecutor extends AbstractAdminCommandExecutor<AdminActivateTenantCommand, Void> {

    private final ICustomerService customerService;
    private final ITenantService tenantService;

    @Autowired
    public AdminActivateTenantCommandExecutor(ICustomerService customerService, ITenantService tenantService) {
        super(AdminActivateTenantCommand.class);
        this.customerService = customerService;
        this.tenantService = tenantService;
    }

    @Override
    protected AdminCommandResponse<Void> doExecute(AdminActivateTenantCommand command, RequestContext requestContext) {
        String tenantName = command.getTenantName();
        Optional<Tenant> existingTenant = tenantService.findByName(tenantName);
        if (existingTenant.isPresent()) {
            return AdminCommandResponse.error(HttpURLConnection.HTTP_CONFLICT,
                    String.format("Tenant %s already exists", tenantName));
        }

        Tenant newTenant = new Tenant()
                .withName(tenantName)
                .withDisplayName(command.getTenantDisplayName())
                .withCustomerName(command.getCustomer())
                .withCloud(command.getCloud());
        tenantService.save(newTenant);
        return AdminCommandResponse.success(String.format("Tenant %s activated successfully", tenantName));
    }

    @Override
    public AdminActionType getType() {
        return AdminActionType.PRIVATE_TENANT_ACTIVATE;
    }

    @Override
    public void validate(AdminActivateTenantCommand command) {
        BadRequestException.checkNotBlank(command.getTenantName(), "tenantName");
        BadRequestException.checkNotBlank(command.getTenantDisplayName(), "tenantDisplayName");
        BadRequestException.checkNotBlank(command.getCloud(), "cloud");
        String customer = command.getCustomer();
        BadRequestException.checkNotBlank(customer, "customer");

        boolean customerExist = customerService.isCustomerExist(customer);
        if (!customerExist) {
            throw new BadRequestException(String.format("Customer %s not found", customer));
        }
    }
}
