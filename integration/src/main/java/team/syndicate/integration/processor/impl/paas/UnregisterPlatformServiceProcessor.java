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
import io.maestro3.sdk.v3.request.paas.UnregisterPlatformServiceRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.paas.IPlatformServiceManager;

@Component
public class UnregisterPlatformServiceProcessor extends AbstractApiRequestProcessor<UnregisterPlatformServiceRequest, String> {

    private final IPlatformServiceManager platformServiceManager;

    @Autowired
    public UnregisterPlatformServiceProcessor(IPlatformServiceManager platformServiceManager) {
        super(UnregisterPlatformServiceRequest.class);
        this.platformServiceManager = platformServiceManager;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.REMOVE_PLATFORM_SERVICE;
    }

    @Override
    protected String processRequest(UnregisterPlatformServiceRequest request, RequestContext requestContext) {
        final String serviceName = request.getServiceName();
        return platformServiceManager.unregisterPlatformService(serviceName);
    }
}
