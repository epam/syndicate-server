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
import io.maestro3.sdk.v3.request.ssh.UpdateKeyEntity;
import io.maestro3.sdk.v3.request.ssh.UpdateKeyRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.ssh_key.UpdateSshKeySpreadEntity;
import team.syndicate.entity.ssh_key.params.UpdateSshKeySpreadingParams;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.ssh_key.ISshKeyManagementService;

import java.util.Collection;
import java.util.Optional;

@Component
public class UpdateSshKeyProcessor extends AbstractApiRequestProcessor<UpdateKeyRequest, Void> {

    private final ISshKeyManagementService keyManagementService;

    @Autowired
    public UpdateSshKeyProcessor(ISshKeyManagementService keyManagementService) {
        super(UpdateKeyRequest.class);
        this.keyManagementService = keyManagementService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.UPDATE_KEYS;
    }

    @Override
    protected Void processRequest(UpdateKeyRequest request, RequestContext requestContext) {
        final String owner = requestContext.getRequester().email();
        final Collection<UpdateSshKeySpreadEntity> entities = request.getKeys().stream()
                .map(this::convert)
                .toList();
        final UpdateSshKeySpreadingParams params = new UpdateSshKeySpreadingParams(request.getName(), entities, request.isAllRegions(), owner);
        keyManagementService.updateKeySpreading(params);
        return null;
    }

    private UpdateSshKeySpreadEntity convert(final UpdateKeyEntity keyEntity) {
        final UpdateSshKeySpreadEntity.UpdateSshKeySpreadingAction action =
                UpdateSshKeySpreadEntity.UpdateSshKeySpreadingAction.fromValue(keyEntity.getState().name());
        if (action == null) {
            throw new BadRequestException("Unsupported update key state: " + keyEntity.getState());
        }
        return new UpdateSshKeySpreadEntity(keyEntity.getCloud().name(), keyEntity.getTenantName().toUpperCase(),
                Optional.ofNullable(keyEntity.getRegion()).map(String::toUpperCase).orElse(null), action);
    }
}
