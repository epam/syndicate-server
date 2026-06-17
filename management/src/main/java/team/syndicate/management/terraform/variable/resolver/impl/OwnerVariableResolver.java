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

package team.syndicate.management.terraform.variable.resolver.impl;

import org.springframework.stereotype.Component;
import team.syndicate.management.terraform.variable.ServerVariableResolvingContext;
import team.syndicate.management.terraform.variable.resolver.IServerContextVariableResolver;
import team.syndicate.terraform.engine.terraform.integration.task.ExecuteTerraformTaskRequest;
import team.syndicate.terraform.engine.terraform.variable.context.AbstractContextVariableResolver;

@Component
public class OwnerVariableResolver extends AbstractContextVariableResolver implements IServerContextVariableResolver {

    public static final String VARIABLE_NAME = "m3_owner";

    public OwnerVariableResolver() {
        super(VARIABLE_NAME);
    }

    @Override
    public Object resolve(final ExecuteTerraformTaskRequest task) {
        return task.getRequester();
    }

    @Override
    public Object resolveForServer(ServerVariableResolvingContext context) {
        return context.requester();
    }
}
