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
import io.maestro3.sdk.v3.request.ssh.DescribeKeysRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Component;
import team.syndicate.entity.ssh_key.params.DescribeSshKeysParams;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractChatRequestProcessor;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.ssh_key.ISshKeyManagementService;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
@Description("This function can be used for describing ssh keys that related to user. " +
        "There are no property required for this function. This function must be called without any parameters. " +
        "All necessary data will be resolved from context")
public class DescribeSshKeysProcessor extends AbstractChatRequestProcessor<DescribeKeysRequest, DescribeKeysRequest, List<SdkKeyPair>> {

    private final ISshKeyManagementService keyManagementService;

    @Autowired
    public DescribeSshKeysProcessor(ISshKeyManagementService keyManagementService) {
        super(DescribeKeysRequest.class);
        this.keyManagementService = keyManagementService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.DESCRIBE_KEYS;
    }

    @Override
    protected List<SdkKeyPair> processRequest(DescribeKeysRequest request, RequestContext requestContext) {
        BadRequestException.checkUnsupportedParam(request.getEmail(), "email");
        BadRequestException.checkUnsupportedParam(request.getMaestroStatuses(), "maestroStatuses");

        final DescribeSshKeysParams params = new DescribeSshKeysParams(requestContext.getRequester().email())
                .withCloud(Optional.ofNullable(request.getCloud()).map(Enum::name).orElse(null))
                .withKeyName(request.getName())
                .withTenantDisplayName(request.getTenantName())
                .withRegionName(request.getRegion());
        return keyManagementService.describeKeys(params).stream()
                .map(Converter.SshKeyPair::convert)
                .sorted(Comparator.comparing(SdkKeyPair::getName)
                        .thenComparing(SdkKeyPair::getCloud)
                        .thenComparing(SdkKeyPair::getTenant)
                        .thenComparing(SdkKeyPair::getRegion))
                .toList();
    }
}
