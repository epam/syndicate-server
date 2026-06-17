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

package team.syndicate.integration.processor.impl.admin;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.core.M3ApiAction;
import io.maestro3.sdk.v3.core.M3RawResult;
import io.maestro3.sdk.v3.core.M3Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.integration.processor.impl.admin.action.AdminAction;
import team.syndicate.integration.processor.impl.admin.action.AdminActionType;
import team.syndicate.integration.processor.impl.admin.executor.IAdminCommandExecutor;
import team.syndicate.integration.processor.impl.admin.executor.ICommandExecutor;
import team.syndicate.integration.processor.impl.extension.SyndicateExtensionRequestWrapper;
import team.syndicate.management.extension.ExtensionActionsHolder;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

@Component
public class AdminRequestProcessor extends AbstractApiRequestProcessor<AdminCommandRequest, M3RawResult> {

    private static final Logger LOG = LoggerFactory.getLogger(AdminRequestProcessor.class);

    private final ExtensionActionsHolder extensionActionsHolder;
    private final ICommandExecutor<SyndicateExtensionRequestWrapper<AdminCommandRequest>, M3RawResult> extensionAdminCommandExecutor;
    private final Map<AdminActionType, IAdminCommandExecutor<?>> adminCommandExecutors = new EnumMap<>(AdminActionType.class);

    @Autowired
    public AdminRequestProcessor(ExtensionActionsHolder extensionActionsHolder,
                                 ICommandExecutor<SyndicateExtensionRequestWrapper<AdminCommandRequest>, M3RawResult> extensionAdminCommandExecutor,
                                 Collection<IAdminCommandExecutor<?>> adminCommandExecutors) {
        super(AdminCommandRequest.class);
        this.extensionActionsHolder = extensionActionsHolder;
        this.extensionAdminCommandExecutor = extensionAdminCommandExecutor;
        adminCommandExecutors.forEach(this::addAdminCommandExecutor);
    }

    private void addAdminCommandExecutor(IAdminCommandExecutor<?> executor) {
        AdminActionType type = executor.getType();
        if (type == null) {
            LOG.error("Admin command executor with missing command type detected: {}", executor.getClass().getName());
            return;
        }
        if (adminCommandExecutors.containsKey(type)) {
            throw new BeanCreationException("Got several admin executors with command type: " + type);
        }
        adminCommandExecutors.put(type, executor);
    }

    @Override
    public ActionType getActionType() {
        return ActionType.EXECUTE_ADMIN_COMMAND;
    }

    @Override
    protected M3RawResult processRequest(AdminCommandRequest request, RequestContext requestContext) {
        final Optional<String> extensionIdForAdminAction = extensionActionsHolder
                .getExtensionIdForAdminAction(request.adminActionType());
        if (extensionIdForAdminAction.isPresent()) {
            return extensionAdminCommandExecutor.execute(new SyndicateExtensionRequestWrapper<>(extensionIdForAdminAction.get(), request), requestContext);
        }

        final AdminCommandResponse<?> result = doProcess(request, requestContext);
        return M3Result.success(request.id(), result);
    }

    private AdminCommandResponse<?> doProcess(AdminCommandRequest request, RequestContext requestContext) {
        AdminActionType adminActionType = AdminActionType.valueOf(request.adminActionType());
        IAdminCommandExecutor<?> executor = adminCommandExecutors.get(adminActionType);
        if (executor == null) {
            String errorMessage = String.format("Admin command type %s is not supported", adminActionType);
            LOG.error(errorMessage);
            return AdminCommandResponse.error(errorMessage);
        }

        return executor.execute(request, requestContext);
    }

    @Override
    protected AdminCommandRequest convertToRequest(M3ApiAction action) {
        if (action instanceof AdminAction adminAction) {
            return new AdminCommandRequest(adminAction.getId(), adminAction.getAdminActionType(), adminAction.getParams());
        }
        throw new IllegalArgumentException("Invalid action received: admin action expected");
    }
}
