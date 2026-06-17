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

package team.syndicate.integration.processor.impl.ssh_key;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.request.ssh.DeleteKeyRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.ssh_key.params.DeleteSshKeyParams;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.ssh_key.ISshKeyManagementService;

@Component
public class DeleteSshKeyProcessor extends AbstractApiRequestProcessor<DeleteKeyRequest, Void> {

    private final ISshKeyManagementService keyManagementService;

    @Autowired
    public DeleteSshKeyProcessor(ISshKeyManagementService keyManagementService) {
        super(DeleteKeyRequest.class);
        this.keyManagementService = keyManagementService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.DELETE_KEY;
    }

    @Override
    protected Void processRequest(DeleteKeyRequest request, RequestContext requestContext) {
        BadRequestException.checkUnsupportedParam(request.getRegion(), "region");
        BadRequestException.checkUnsupportedParam(request.getTenantName(), "tenant name");

        final DeleteSshKeyParams params = new DeleteSshKeyParams(request.getName(), requestContext.getRequester().email());
        keyManagementService.deleteKey(params);
        return null;
    }
}
