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
import io.maestro3.sdk.v3.model.instance.SdkKeyPair;
import io.maestro3.sdk.v3.request.ssh.AddKeyRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Component;
import team.syndicate.entity.ssh_key.SshKeyDto;
import team.syndicate.entity.ssh_key.params.AddSshKeyParams;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.integration.processor.impl.AbstractChatRequestProcessor;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.ssh_key.ISshKeyManagementService;

import java.util.Optional;

@Component
@Description("This function can be used for creating an ssh keys that will be related to user. " +
        "This function required ssh key name as parameter. Parameter allTenant must always be true. " +
        "In response user will receive private key part that can be used to connect to VM")
public class AddSshKeyProcessor extends AbstractChatRequestProcessor<AddKeyRequest, SdkKeyPair, SdkKeyPair> {

    private final ISshKeyManagementService keyManagementService;

    @Autowired
    public AddSshKeyProcessor(ISshKeyManagementService keyManagementService) {
        super(AddKeyRequest.class);
        this.keyManagementService = keyManagementService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.ADD_KEY;
    }

    @Override
    protected SdkKeyPair processRequest(AddKeyRequest request, RequestContext requestContext) {
        final AddSshKeyParams params = new AddSshKeyParams()
                .withName(request.getName())
                .withPublicPart(request.getPublicKey())
                .withCloud(Optional.ofNullable(request.getCloud()).map(Enum::name).orElse(null))
                .withTenantDisplayName(request.getTenantName())
                .withRegionName(request.getRegion())
                .withAllTenants(request.isAllTenants())
                .withRequester(requestContext.getRequester().email());
        final SshKeyDto sshKeyDto = keyManagementService.addKey(params);
        return Converter.SshKeyPair.convert(sshKeyDto);
    }
}
