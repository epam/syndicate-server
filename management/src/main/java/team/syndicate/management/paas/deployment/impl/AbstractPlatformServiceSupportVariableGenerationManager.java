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

package team.syndicate.management.paas.deployment.impl;

import team.syndicate.entity.db.paas.PlatformServiceEntry;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.management.model.paas.PlatformServiceVariable;
import team.syndicate.management.paas.deployment.IPlatformServiceDeploymentManager;
import team.syndicate.management.terraform.variable.ITerraformVariableGenerationHandler;
import team.syndicate.management.terraform.variable.ServerVariableResolvingContext;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformVariableType;
import team.syndicate.terraform.engine.terraform.variable.prefix.IInputFilterVariablePrefixHandler;
import team.syndicate.utils.CollectionUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public abstract class AbstractPlatformServiceSupportVariableGenerationManager implements IPlatformServiceDeploymentManager {

    private final ITerraformVariableGenerationHandler variableGenerationHandler;
    private final Collection<IInputFilterVariablePrefixHandler> inputFilterHandlers;

    protected AbstractPlatformServiceSupportVariableGenerationManager(ITerraformVariableGenerationHandler variableGenerationHandler,
                                                                      List<IInputFilterVariablePrefixHandler> inputFilterHandlers) {
        this.variableGenerationHandler = variableGenerationHandler;
        this.inputFilterHandlers = inputFilterHandlers;
    }

    @Override
    public PlatformServiceEntry activateService(final Tenant tenant, final Region region,
                                                final Map<String, String> providerParams,
                                                final Map<String, TerraformUserVariable> userVariables,
                                                final String requester, final String serviceName) {
        final ServerVariableResolvingContext context = new ServerVariableResolvingContext(requester);
        final Collection<TerraformUserVariable> serverContextVariables =
                generateServerContextVariables(providerParams, userVariables, context);
        final Map<String, TerraformUserVariable> variables;
        if (CollectionUtils.isEmpty(serverContextVariables)) {
            variables = userVariables;
        } else {
            variables = new HashMap<>(userVariables);
            serverContextVariables.forEach(contextVar -> variables.put(contextVar.getName(), contextVar));
        }
        return handleServiceActivation(tenant, region, providerParams, variables, requester, serviceName);
    }

    private Collection<TerraformUserVariable> generateServerContextVariables(final Map<String, String> providerParams,
                                                                             final Map<String, TerraformUserVariable> userVariables,
                                                                             final ServerVariableResolvingContext context) {
        final Collection<PlatformServiceVariable> serviceVariables = getDeclaredServiceVariables(providerParams);
        if (CollectionUtils.isEmpty(serviceVariables)) {
            return Collections.emptySet();
        }

        return serviceVariables.stream()
                .map(serviceVariable -> generateServerContextVariable(serviceVariable, userVariables.get(serviceVariable.name()), context))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());
    }

    private Optional<TerraformUserVariable> generateServerContextVariable(final PlatformServiceVariable serviceVariable,
                                                                          final TerraformUserVariable userVariable,
                                                                          final ServerVariableResolvingContext context) {
        final Optional<Object> value = variableGenerationHandler.resolveForServer(serviceVariable, userVariable, context);
        return value.map(val -> new TerraformUserVariable()
                .withName(serviceVariable.name())
                .withType(TerraformVariableType.valueOf(serviceVariable.type().name()))
                .withValue(val));
    }

    protected abstract PlatformServiceEntry handleServiceActivation(final Tenant tenant, final Region region,
                                                                    final Map<String, String> providerParams,
                                                                    final Map<String, TerraformUserVariable> userVariables,
                                                                    final String requester, final String serviceName);

    @Override
    public Collection<PlatformServiceVariable> getServiceVariables(final Map<String, String> providerParams) {
        final Collection<PlatformServiceVariable> serviceVariables = getDeclaredServiceVariables(providerParams);
        if (CollectionUtils.isEmpty(serviceVariables)) {
            return Collections.emptySet();
        }
        return serviceVariables.stream()
                .filter(this::acceptInput)
                .filter(variable -> !variableGenerationHandler.accept(variable, true))
                .collect(Collectors.toSet());
    }

    private boolean acceptInput(final PlatformServiceVariable serviceVariable) {
        final Collection<IInputFilterVariablePrefixHandler> acceptedHandlers = inputFilterHandlers.stream()
                .filter(handler -> handler.accept(serviceVariable.name()))
                .toList();
        if (acceptedHandlers.isEmpty()) {
            return true;
        }

        return acceptedHandlers.stream().anyMatch(handler -> handler.acceptInput(serviceVariable.name()));
    }

    protected abstract Collection<PlatformServiceVariable> getDeclaredServiceVariables(final Map<String, String> providerParams);
}
