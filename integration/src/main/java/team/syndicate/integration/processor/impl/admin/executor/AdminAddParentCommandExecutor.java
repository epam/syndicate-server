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
import team.syndicate.entity.db.application.Application;
import team.syndicate.entity.db.application.ApplicationType;
import team.syndicate.entity.db.customer.Customer;
import team.syndicate.entity.db.parent.Parent;
import team.syndicate.entity.db.parent.ParentType;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.admin.AdminCommandResponse;
import team.syndicate.integration.processor.impl.admin.action.AdminActionType;
import team.syndicate.integration.processor.impl.admin.command.AdminAddParentCommand;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.service.IApplicationService;
import team.syndicate.management.service.ICustomerService;
import team.syndicate.management.service.IParentService;
import team.syndicate.utils.StringUtils;

@Component
public class AdminAddParentCommandExecutor extends AbstractAdminCommandExecutor<AdminAddParentCommand, Void> {

    private final ICustomerService customerService;
    private final IApplicationService applicationService;
    private final IParentService parentService;

    @Autowired
    public AdminAddParentCommandExecutor(ICustomerService customerService,
                                         IApplicationService applicationService,
                                         IParentService parentService) {
        super(AdminAddParentCommand.class);
        this.customerService = customerService;
        this.applicationService = applicationService;
        this.parentService = parentService;
    }

    @Override
    public void validate(final AdminAddParentCommand command) {
        BadRequestException.checkNotBlank(command.getCustomerId(), "customerId");
        BadRequestException.checkNotBlank(command.getApplicationId(), "applicationId");
        final String type = command.getType();
        BadRequestException.checkNotBlank(type, "type");
        final ParentType parentType = ParentType.fromString(type);
        if (parentType == null) {
            throw new BadRequestException("Unsupported parent type: " + type);
        }
    }

    @Override
    protected AdminCommandResponse<Void> doExecute(final AdminAddParentCommand command,
                                                   final RequestContext requestContext) {
        final Customer customer = customerService.findByName(command.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", command.getCustomerId()));
        final Application application = applicationService.find(command.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application", command.getApplicationId()));

        final ParentType parentType = ParentType.fromString(command.getType());
        if (!parentType.isAllowMultiple() && parentService.isParentExist(parentType)) {
            throw new BadRequestException(String.format("Parent with type %s already exists", parentType));
        }
        final ApplicationType applicationType = ApplicationType.fromString(application.getType());
        if (applicationType == null || !parentType.supportApplicationType(applicationType.name())) {
            throw new BadRequestException(String.format("Parent type %s does not support '%s' application's type",
                    parentType, application.getApplicationId()));
        }
        if (!applicationType.isIndependent()) {
            final String primaryParentId = (String) command.getMeta().get(Parent.Fields.PRIMARY_PARENT_ID);
            if (StringUtils.isBlank(primaryParentId)) {
                throw new BadRequestException(String.format("Application '%s' is of type %s and requires a primary parent to be specified",
                        application.getApplicationId(), applicationType));
            }
            parentService.find(primaryParentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Parent", primaryParentId));
        }

        final Parent parent = new Parent()
                .withCustomerId(customer.getName())
                .withApplicationId(application.getApplicationId())
                .withDescription(command.getDescription())
                .withType(parentType.name())
                .withMeta(command.getMeta());
        parentService.save(parent);
        return AdminCommandResponse.success(String.format("Parent created: %s", parent.getParentId()));
    }

    @Override
    public AdminActionType getType() {
        return AdminActionType.ADD_PARENT;
    }
}
