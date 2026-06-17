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
import io.maestro3.sdk.v3.request.script.UploadScriptRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.file.FileInfo;
import team.syndicate.entity.script.params.UploadScriptParams;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.script.IUserScriptManagementService;

@Component
public class UploadScriptProcessor extends AbstractApiRequestProcessor<UploadScriptRequest, SdkScript> {

    private final IUserScriptManagementService userScriptManagementService;

    @Autowired
    public UploadScriptProcessor(IUserScriptManagementService userScriptManagementService) {
        super(UploadScriptRequest.class);
        this.userScriptManagementService = userScriptManagementService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.UPLOAD_SCRIPT;
    }

    @Override
    protected SdkScript processRequest(UploadScriptRequest request, RequestContext requestContext) {
        final String cloud = request.getCloud().name();
        final String tenantDisplayName = request.getTenantName();
        final String scriptName = request.getFileName();
        final String content = request.getContent();
        final String owner = requestContext.getRequester().email();

        final UploadScriptParams params = new UploadScriptParams()
                .withCloud(cloud)
                .withTenantDisplayName(tenantDisplayName)
                .withScriptName(scriptName)
                .withContent(content)
                .withOwner(owner);
        final FileInfo scriptFileInfo = userScriptManagementService.uploadUserScript(params);
        return Converter.Script.convert(scriptFileInfo);
    }
}
