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

package team.syndicate.integration.component.controller.sdk.impl;

import io.maestro3.sdk.internal.M3SdkConstants;
import io.maestro3.sdk.internal.signer.IM3Signer;
import io.maestro3.sdk.v3.core.M3ApiAction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import team.syndicate.integration.component.AbstractIntegrationProcessor;
import team.syndicate.integration.component.RawAction;
import team.syndicate.integration.component.controller.sdk.IApiController;
import team.syndicate.integration.processor.IApiRequestProcessor;
import team.syndicate.integration.processor.impl.extension.SyndicateExtensionApiRequestProcessor;
import team.syndicate.management.constant.ApiConstants;
import team.syndicate.management.extension.ExtensionActionsHolder;
import team.syndicate.management.service.ISdkKeyService;

import java.util.Collection;

@RestController
@RequestMapping(ApiConstants.API_CONTROLLER_SUFFIX)
public final class ApiController extends AbstractIntegrationProcessor<M3ApiAction> implements IApiController {

    @Autowired
    public ApiController(IM3Signer signer,
                         ISdkKeyService sdkKeyService,
                         Collection<IApiRequestProcessor> requestProcessors,
                         SyndicateExtensionApiRequestProcessor extensionApiRequestProcessor,
                         ExtensionActionsHolder extensionActionsHolder) {
        super(signer, sdkKeyService, requestProcessors, extensionApiRequestProcessor, extensionActionsHolder);
    }

    @Override
    @PostMapping()
    public String processRequest(@RequestBody String encryptedPayload,
                                 @RequestHeader(M3SdkConstants.ACCESS_KEY_HEADER) String accessKey) {
        return processIntegrationRequest(encryptedPayload, accessKey);
    }

    @Override
    protected M3ApiAction convert(RawAction rawAction) {
        return rawAction.toM3ApiAction();
    }
}

