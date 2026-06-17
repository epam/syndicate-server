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

package team.syndicate.integration.processor.impl.paas;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.model.terraform.template.SdkTerraformTemplateVariable;
import io.maestro3.sdk.v3.request.paas.GetPlatformServiceVariablesInfoRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.model.paas.PlatformServiceVariable;
import team.syndicate.management.paas.IPlatformServiceManager;

import java.util.Collection;
import java.util.List;

@Component
public class GetPlatformServiceVariablesInfoProcessor
        extends AbstractApiRequestProcessor<GetPlatformServiceVariablesInfoRequest, List<SdkTerraformTemplateVariable>> {

    private final IPlatformServiceManager platformServiceManager;

    @Autowired
    public GetPlatformServiceVariablesInfoProcessor(IPlatformServiceManager platformServiceManager) {
        super(GetPlatformServiceVariablesInfoRequest.class);
        this.platformServiceManager = platformServiceManager;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.GET_SERVICE_VARIABLES_INFO;
    }

    @Override
    protected List<SdkTerraformTemplateVariable> processRequest(GetPlatformServiceVariablesInfoRequest request, RequestContext requestContext) {
        final String serviceName = request.getServiceName();
        final Collection<PlatformServiceVariable> serviceVariables = platformServiceManager.getServiceVariables(serviceName);
        return serviceVariables.stream()
                .map(this::convert)
                .toList();
    }

    private SdkTerraformTemplateVariable convert(final PlatformServiceVariable serviceVariable) {
        final SdkTerraformTemplateVariable sdkVariable = new SdkTerraformTemplateVariable();
        sdkVariable.setName(serviceVariable.name());
        sdkVariable.setType(serviceVariable.type());
        sdkVariable.setValue(serviceVariable.value());
        sdkVariable.setDefaultValue(serviceVariable.defaultValue());
        sdkVariable.setDescription(serviceVariable.description());
        sdkVariable.setSensitive(serviceVariable.sensitive());
        return sdkVariable;
    }
}
