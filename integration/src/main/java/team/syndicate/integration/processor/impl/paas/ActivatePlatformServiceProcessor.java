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
import io.maestro3.sdk.v3.request.paas.ActivatePlatformServiceRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.paas.params.ActivatePlatformServiceParams;
import team.syndicate.entity.paas.PlatformServiceEntryInfo;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.paas.IPlatformServiceManager;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformVariableType;
import team.syndicate.utils.CollectionUtils;

import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ActivatePlatformServiceProcessor extends AbstractApiRequestProcessor<ActivatePlatformServiceRequest, PlatformServiceEntryInfo> {

    private final IPlatformServiceManager platformServiceManager;

    @Autowired
    public ActivatePlatformServiceProcessor(IPlatformServiceManager platformServiceManager) {
        super(ActivatePlatformServiceRequest.class);
        this.platformServiceManager = platformServiceManager;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.ACTIVATE_PLATFORM_SERVICE;
    }

    @Override
    protected PlatformServiceEntryInfo processRequest(ActivatePlatformServiceRequest request, RequestContext requestContext) {
        final Map<String, TerraformUserVariable> userVariables = convertVariables(request.getVariables());
        final ActivatePlatformServiceParams params = new ActivatePlatformServiceParams()
                .withServiceName(request.getServiceName())
                .withCloud(request.getCloud().name())
                .withTenantDisplayName(request.getTenantName())
                .withRegionName(request.getRegion())
                .withVariables(userVariables)
                .withRequester(requestContext.getRequester().email())
                .withExpireAfterHours(request.getExpireAfter());
        return platformServiceManager.activateService(params);
    }

    private Map<String, TerraformUserVariable> convertVariables(final Map<String, SdkTerraformTemplateVariable> variables) {
        if (CollectionUtils.isEmpty(variables)) {
            return Collections.emptyMap();
        }

        return variables.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> this.convertVariable(entry.getValue())));
    }

    private TerraformUserVariable convertVariable(final SdkTerraformTemplateVariable variable) {
        return new TerraformUserVariable()
                .withName(variable.getName())
                .withValue(variable.getValue())
                .withType(TerraformVariableType.valueOf(variable.getType().name()));
    }
}
