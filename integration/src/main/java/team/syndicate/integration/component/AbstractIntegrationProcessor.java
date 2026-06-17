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

package team.syndicate.integration.component;

import com.fasterxml.jackson.core.type.TypeReference;
import io.maestro3.sdk.internal.M3SdkConstants;
import io.maestro3.sdk.internal.signer.IM3Signer;
import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.core.M3ApiAction;
import io.maestro3.sdk.v3.core.M3BatchResult;
import io.maestro3.sdk.v3.core.M3RawResult;
import io.maestro3.sdk.v3.core.M3Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.BeanCreationException;
import team.syndicate.integration.component.context.Requester;
import team.syndicate.integration.processor.IApiRequestProcessor;
import team.syndicate.integration.processor.IRequestProcessor;
import team.syndicate.integration.processor.impl.extension.SyndicateExtensionApiRequestProcessor;
import team.syndicate.integration.processor.impl.extension.SyndicateExtensionRequestWrapper;
import team.syndicate.management.exception.api.AuthException;
import team.syndicate.management.extension.ExtensionActionsHolder;
import team.syndicate.management.service.ISdkKeyService;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.JsonUtils;
import team.syndicate.utils.StringUtils;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public abstract class AbstractIntegrationProcessor<A extends M3ApiAction> {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final IM3Signer signer;
    private final ISdkKeyService sdkKeyService;
    private final Map<ActionType, IApiRequestProcessor> requestProcessorsByActionType = new EnumMap<>(ActionType.class);

    // extensions
    private final IRequestProcessor<SyndicateExtensionRequestWrapper<RawAction>> extensionApiRequestProcessor;
    private final ExtensionActionsHolder extensionActionsHolder;

    protected AbstractIntegrationProcessor(IM3Signer signer, ISdkKeyService sdkKeyService,
                                           Collection<IApiRequestProcessor> requestProcessors,
                                           SyndicateExtensionApiRequestProcessor extensionApiRequestProcessor,
                                           ExtensionActionsHolder extensionActionsHolder) {
        this.signer = signer;
        this.sdkKeyService = sdkKeyService;
        this.extensionApiRequestProcessor = extensionApiRequestProcessor;
        requestProcessors.forEach(this::addRequestProcessor);
        this.extensionActionsHolder = extensionActionsHolder;
    }

    private void addRequestProcessor(IApiRequestProcessor processor) {
        ActionType actionType = processor.getActionType();
        if (actionType == null) {
            logger.error("Processor with missing action type detected: {}", processor.getClass().getName());
            return;
        }
        if (requestProcessorsByActionType.containsKey(actionType)) {
            throw new BeanCreationException("Got several processors with action type: " + actionType);
        }
        requestProcessorsByActionType.put(actionType, processor);
    }

    protected String processIntegrationRequest(String encryptedPayload,
                                               Map<String, Object> headers) {
        String accessKey = (String) headers.get(M3SdkConstants.ACCESS_KEY_HEADER);
        return processIntegrationRequest(encryptedPayload, accessKey);
    }

    protected String processIntegrationRequest(String encryptedPayload,
                                               String accessKey) {
        String decryptedPayload;
        try {
            decryptedPayload = signer.decrypt(encryptedPayload, accessKey);
        } catch (Exception e) {
            logger.warn("[AUTH] Payload decryption failed for accessKey: {}. Error: {}", accessKey, e.getMessage());
            throw e;
        }

        Optional<String> owner = sdkKeyService.getOwnerByAccessKey(accessKey);
        if (owner.isEmpty()) {
            logger.warn("[AUTH] Owner not found for accessKey: {}. SdkKey missing or expired", accessKey);
            throw new AuthException();
        }
        Requester requester = new Requester(owner.get());

        Collection<RawAction> rawActions = JsonUtils.parseJson(decryptedPayload, new TypeReference<>() {});
        M3BatchResult result = processApiActions(rawActions, requester);
        String jsonResponse = JsonUtils.convertToJson(result);
        return signer.encrypt(jsonResponse, accessKey);
    }

    private M3BatchResult processApiActions(Collection<RawAction> rawActions, Requester requester) {
        M3BatchResult batchResult = new M3BatchResult();
        if (CollectionUtils.isEmpty(rawActions)) {
            return batchResult;
        }

        for (RawAction action : rawActions) {
            MDC.put("actionId", action.id());
            MDC.put("actionType", action.type());
            try {
                M3RawResult actionResult = processSingleApiAction(action, requester);
                batchResult.addResponse(actionResult);
            } catch (Exception e) {
                String errorMessage = "Unexpected error occurred";
                logger.error(errorMessage, e);
                batchResult.addResponse(M3Result.error(action.id(), errorMessage));
            } finally {
                MDC.clear();
            }
        }

        return batchResult;
    }

    private M3RawResult processSingleApiAction(RawAction rawAction, Requester requester) {
        String actionId = rawAction.id();
        String actionType = rawAction.type();
        if (StringUtils.isBlank(actionType)) {
            return M3Result.error(actionId, "'actionType' is missing");
        }

        A action = convert(rawAction);
        IApiRequestProcessor requestProcessor = requestProcessorsByActionType.get(action.getType());
        if (requestProcessor == null) {
            String errorMessage = String.format("Action with type '%s' is not supported", actionType);
            logger.error(errorMessage);
            return M3Result.error(actionId, errorMessage);
        }

        return requestProcessor.processAction(action, requester);
    }

    protected abstract A convert(final RawAction rawAction);
}
