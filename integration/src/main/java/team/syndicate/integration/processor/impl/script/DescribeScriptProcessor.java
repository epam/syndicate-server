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

package team.syndicate.integration.processor.impl.script;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.model.script.SdkScript;
import io.maestro3.sdk.v3.request.script.DescribeScriptRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.script.UserScriptDto;
import team.syndicate.entity.script.params.DescribeScriptParams;
import team.syndicate.entity.script.params.ListScriptsParams;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.script.IUserScriptManagementService;
import team.syndicate.utils.StringUtils;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Component
public class DescribeScriptProcessor extends AbstractApiRequestProcessor<DescribeScriptRequest, List<SdkScript>> {

    private final IUserScriptManagementService userScriptManagementService;

    @Autowired
    public DescribeScriptProcessor(IUserScriptManagementService userScriptManagementService) {
        super(DescribeScriptRequest.class);
        this.userScriptManagementService = userScriptManagementService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.DESCRIBE_SCRIPT;
    }

    @Override
    protected List<SdkScript> processRequest(DescribeScriptRequest request, RequestContext requestContext) {
        final String cloud = request.getCloud().name();
        final String tenantDisplayName = request.getTenantName();
        final String scriptName = request.getFileName();
        final String owner = requestContext.getRequester().email();

        if (StringUtils.isBlank(scriptName)) {
            final ListScriptsParams params = new ListScriptsParams()
                    .withCloud(cloud)
                    .withTenantDisplayName(tenantDisplayName)
                    .withOwner(owner);
            return userScriptManagementService.listUserScripts(params).stream()
                    .map(Converter.Script::convert)
                    .sorted(Comparator.comparing(SdkScript::getFileName))
                    .toList();
        }

        final DescribeScriptParams params = new DescribeScriptParams()
                .withCloud(cloud)
                .withTenantDisplayName(tenantDisplayName)
                .withScriptName(scriptName)
                .withOwner(owner);
        final UserScriptDto userScriptDto = userScriptManagementService.describeUserScript(params);
        final SdkScript sdkScript = Converter.Script.convert(userScriptDto);
        return Collections.singletonList(sdkScript);
    }
}
