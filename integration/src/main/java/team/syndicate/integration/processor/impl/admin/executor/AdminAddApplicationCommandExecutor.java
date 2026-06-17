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
import team.syndicate.entity.application.AddApplicationParams;
import team.syndicate.entity.db.application.Application;
import team.syndicate.entity.db.application.ApplicationType;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.admin.AdminCommandResponse;
import team.syndicate.integration.processor.impl.admin.action.AdminActionType;
import team.syndicate.integration.processor.impl.admin.command.AdminAddApplicationCommand;
import team.syndicate.management.application.IApplicationManagementService;
import team.syndicate.management.exception.api.BadRequestException;

@Component
public class AdminAddApplicationCommandExecutor extends AbstractAdminCommandExecutor<AdminAddApplicationCommand, Void> {

    private final IApplicationManagementService applicationManagementService;
    private final ThreadLocal<AddApplicationParams> paramsThreadLocal = new ThreadLocal<>();

    @Autowired
    public AdminAddApplicationCommandExecutor(IApplicationManagementService applicationManagementService) {
        super(AdminAddApplicationCommand.class);
        this.applicationManagementService = applicationManagementService;
    }

    @Override
    public void validate(final AdminAddApplicationCommand command) {
        BadRequestException.checkNotBlank(command.getCustomerId(), "customerId");
        final String type = command.getType();
        BadRequestException.checkNotBlank(type, "type");
        final ApplicationType applicationType = ApplicationType.fromString(type);
        if (applicationType == null) {
            throw new BadRequestException("Unsupported application type: " + type);
        }

        final AddApplicationParams params = convertToParams(command, applicationType);
        try {
            applicationType.validateSecretSpecified(params);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException(e.getMessage());
        }
        paramsThreadLocal.set(params);
    }

    private AddApplicationParams convertToParams(final AdminAddApplicationCommand command,
                                                 final ApplicationType applicationType) {
        return new AddApplicationParams()
                .withCustomerId(command.getCustomerId())
                .withType(applicationType)
                .withMeta(command.getMeta())
                .withDescription(command.getDescription())
                .withSecret(command.getSecret())
                .withSecretPlaceholder(command.getSecretPlaceholder())
                .withForce(command.isForce());
    }

    @Override
    protected AdminCommandResponse<Void> doExecute(final AdminAddApplicationCommand command, final RequestContext requestContext) {
        try {
            final Application application = applicationManagementService.add(paramsThreadLocal.get());
            return AdminCommandResponse.success(String.format("Application created: %s", application.getApplicationId()));
        } finally {
            paramsThreadLocal.remove();
        }
    }

    @Override
    public AdminActionType getType() {
        return AdminActionType.ADD_APPLICATION;
    }
}
