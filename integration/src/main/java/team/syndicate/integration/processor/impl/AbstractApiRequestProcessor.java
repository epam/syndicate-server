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

package team.syndicate.integration.processor.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import io.maestro3.sdk.v3.core.M3ApiAction;
import io.maestro3.sdk.v3.core.M3RawResult;
import io.maestro3.sdk.v3.core.M3Result;
import io.maestro3.sdk.v3.request.IRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.component.context.Requester;
import team.syndicate.integration.processor.IApiRequestProcessor;
import team.syndicate.management.exception.api.ServerException;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ITenantService;
import team.syndicate.utils.JsonUtils;

import java.lang.reflect.Type;
import java.util.Optional;

public abstract class AbstractApiRequestProcessor<REQ extends IRequest, RES> implements IApiRequestProcessor {

    private static final Logger LOG = LoggerFactory.getLogger(AbstractApiRequestProcessor.class);

    private final TypeReference<REQ> requestType;
    protected final Class<REQ> requestClass;

    protected IRegionService regionService;
    protected ITenantService tenantService;

    protected AbstractApiRequestProcessor(Class<REQ> requestClass) {
        this.requestType = new TypeReference<>() {
            @Override
            public Type getType() {
                return requestClass;
            }
        };
        this.requestClass = requestClass;
    }

    @Override
    public M3RawResult processAction(M3ApiAction action, Requester requester) {
        String actionId = action.getId();
        try {
            REQ request = convertToRequest(action);
            RequestContext requestContext = new RequestContext(requester, regionService, tenantService);
            RES result = processRequest(request, requestContext);
            if (result instanceof M3RawResult rawResult) {
                return rawResult;
            }
            return M3Result.success(actionId, result);
        } catch (ServerException e) {
            LOG.error("An error occurred during request processing: {}", e.getMessage());
            return M3Result.error(actionId, e.getMessage(), e.getMessage(), e.getErrorCode());
        } catch (Exception e) {
            LOG.error("An error occurred during request processing: {}", e.getMessage(), e);
            return M3Result.error(actionId, e.getMessage());
        }
    }

    protected REQ convertToRequest(M3ApiAction action) {
        String body = Optional.ofNullable(action.getParams())
                .map(params -> params.get("body"))
                .map(String.class::cast)
                .orElse(null);
        return JsonUtils.parseJson(body, requestType);
    }

    protected abstract RES processRequest(REQ request, RequestContext requestContext);
}
