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

import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.admin.AdminCommandRequest;
import team.syndicate.integration.processor.impl.admin.AdminCommandResponse;
import team.syndicate.utils.JsonUtils;

import java.util.Map;

public abstract class AbstractAdminCommandExecutor<C, I> implements IAdminCommandExecutor<C> {

    private final Class<C> commandType;

    protected AbstractAdminCommandExecutor(Class<C> commandType) {
        this.commandType = commandType;
    }

    @Override
    public AdminCommandResponse<?> execute(AdminCommandRequest request, RequestContext requestContext) {
        C command = convert(request);
        validate(command);
        return doExecute(command, requestContext);
    }

    @Override
    public C convert(AdminCommandRequest request) {
        Map<String, Object> params = request.params();
        return JsonUtils.convertValue(params, commandType);
    }

    protected abstract AdminCommandResponse<I> doExecute(C command, RequestContext requestContext);
}
