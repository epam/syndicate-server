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
import team.syndicate.management.terraform.variable.resolver.IServerGenerativeVariablePrefixHandler;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformVariableType;
import team.syndicate.terraform.engine.terraform.variable.prefix.AbstractTerraformVariablePrefixHandler;

import java.util.Objects;

@Component
public class UsernameVariablePrefixResolver extends AbstractTerraformVariablePrefixHandler
        implements IServerGenerativeVariablePrefixHandler {

    private static final String FLAG = "u";

    public UsernameVariablePrefixResolver() {
        super(FLAG);
    }

    @Override
    public Object generateForServer(final ServerVariableResolvingContext context) {
        return context.requester();
    }

    @Override
    public boolean accept(final String variableName, final TerraformVariableType type, final Object defaultValue, final Object value) {
        if (!accept(variableName)) {
            return false;
        }
        if (TerraformVariableType.STRING != type) {
            return false;
        }
        if (Objects.nonNull(defaultValue)) {
            return false;
        }
        return Objects.isNull(value);
    }

    @Override
    public Object generateValue() {
        throw new UnsupportedOperationException();
    }
}
