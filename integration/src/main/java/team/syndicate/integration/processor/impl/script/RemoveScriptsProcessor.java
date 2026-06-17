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
import io.maestro3.sdk.v3.request.script.RemoveScriptsRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.script.params.DeleteScriptsParams;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.script.IUserScriptManagementService;

import java.util.HashSet;
import java.util.Set;

@Component
public class RemoveScriptsProcessor extends AbstractApiRequestProcessor<RemoveScriptsRequest, Void> {

    private final IUserScriptManagementService userScriptManagementService;

    @Autowired
    public RemoveScriptsProcessor(IUserScriptManagementService userScriptManagementService) {
        super(RemoveScriptsRequest.class);
        this.userScriptManagementService = userScriptManagementService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.REMOVE_SCRIPT;
    }

    @Override
    protected Void processRequest(RemoveScriptsRequest request, RequestContext requestContext) {
        final String cloud = request.getCloud().name();
        final String tenantDisplayName = request.getTenantName();
        final Set<String> scriptNames = new HashSet<>(request.getFileNames());
        final String owner = requestContext.getRequester().email();

        final DeleteScriptsParams params = new DeleteScriptsParams()
                .withCloud(cloud)
                .withTenantDisplayName(tenantDisplayName)
                .withScriptNames(scriptNames)
                .withOwner(owner);
        userScriptManagementService.deleteUserScripts(params);
        return null;
    }
}
