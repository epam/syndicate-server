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

package team.syndicate.integration.component.controller.extension;

import com.fasterxml.jackson.core.type.TypeReference;
import io.maestro3.sdk.v3.core.M3Result;
import io.maestro3.sdk.v3.core.ResultStatus;
import io.maestro3.sdk.v3.core.StaticPrincipal;
import io.maestro3.sdk.v3.request.ExecuteAdminCommandRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import team.syndicate.entity.db.extension.SyndicateExtension;
import team.syndicate.entity.db.extension.SyndicateExtensionApiCommandInfo;
import team.syndicate.entity.db.extension.SyndicateExtensionApiContext;
import team.syndicate.integration.component.controller.ApiResponse;
import team.syndicate.integration.util.ApiUtils;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.constant.ApiConstants;
import team.syndicate.management.exception.api.AuthException;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.extension.ExtensionActionsHolder;
import team.syndicate.management.service.ISyndicateExtensionService;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.JsonUtils;
import team.syndicate.utils.StringUtils;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

@RestController
@RequestMapping(ApiConstants.EXTENSION_ROOT_PREFIX)
public class ExtensionActionController {

    private static final Logger LOG = LoggerFactory.getLogger(ExtensionActionController.class);

    private final ExtensionActionsHolder extensionActionsHolder;
    private final ISyndicateExtensionService extensionService;
    private final IAgentClientFactory clientFactory;

    private final String basePath;

    @Autowired
    public ExtensionActionController(ExtensionActionsHolder extensionActionsHolder,
                                     ISyndicateExtensionService extensionService,
                                     IAgentClientFactory clientFactory,
                                     @Value("${server.servlet.context-path}") String contextPath) {
        this.extensionActionsHolder = extensionActionsHolder;
        this.extensionService = extensionService;
        this.clientFactory = clientFactory;
        this.basePath = contextPath + ApiConstants.EXTENSION_ROOT_PREFIX;
    }

    @RequestMapping(value = "/**", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH, RequestMethod.DELETE})
    public ResponseEntity<ApiResponse<Object>> handleExtensionAction(final HttpServletRequest request,
                                                                     final Authentication authentication) {
        final String requestPath = request.getRequestURI().substring(basePath.length());
        final String requestMethod = HttpMethod.valueOf(request.getMethod()).name();
        final SyndicateExtensionApiContext extensionApiContext = extensionActionsHolder.getExtensionApiContext(requestMethod, requestPath)
                .orElseThrow(() -> new ResourceNotFoundException("No extension found for the requested action"));

        final SyndicateExtensionApiCommandInfo commandInfo = extensionApiContext.commandInfo();
        checkPermissions(authentication, commandInfo.roleRequired());

        final Map<String, String> urlParams = getUrlParams(request, commandInfo.requiredUrlParameters());
        final Map<String, Object> bodyParams = getBodyParams(request, commandInfo.requiredBodyParameters());

        final ApiResponse<Object> apiResponse = proxyRequestToExtension(extensionApiContext, urlParams, bodyParams);
        return ApiUtils.convert(apiResponse);
    }

    private void checkPermissions(final Authentication authentication, final String requiredRole) {
        final String requiredAuthority = "ROLE_" + requiredRole;
        authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.equals(requiredAuthority))
                .findFirst()
                .orElseThrow(() -> new AuthException("User does not have required role: " + requiredRole));
    }

    private Map<String, String> getUrlParams(final HttpServletRequest request, final Collection<String> requiredParams) {
        final Map<String, String> params = new HashMap<>();
        request.getParameterMap().forEach((key, values) -> {
            if (values != null && values.length > 0) {
                params.put(key, values[0]);
            }
        });

        checkMissingParams(params, requiredParams);
        return params;
    }

    private Map<String, Object> getBodyParams(final HttpServletRequest request, final Collection<String> requiredParams) {
        if (HttpMethod.GET.matches(request.getMethod()) || request.getContentType() == null) {
            return Collections.emptyMap();
        }

        final Map<String, Object> params = new HashMap<>();
        try (final InputStream inputStream = request.getInputStream()) {
            final String body = StreamUtils.copyToString(inputStream, Charset.defaultCharset());
            if (StringUtils.isNotBlank(body)) {
                final Map<String, Object> bodyParams = JsonUtils.parseJson(body, new TypeReference<>() {});
                params.putAll(bodyParams);
            }
        } catch (Exception e) {
            LOG.error("Failed to read request body parameters", e);
        }

        checkMissingParams(params, requiredParams);
        return params;
    }

    private void checkMissingParams(final Map<String, ?> requestParams, final Collection<String> requiredParams) {
        final Collection<String> missingRequiredParams = new HashSet<>(requiredParams);
        missingRequiredParams.removeAll(requestParams.keySet());
        if (CollectionUtils.isNotEmpty(missingRequiredParams)) {
            throw new BadRequestException("Missing required parameter: " + missingRequiredParams.iterator().next());
        }
    }

    private ApiResponse<Object> proxyRequestToExtension(final SyndicateExtensionApiContext extensionApiContext,
                                                        final Map<String, String> requestUrlParams,
                                                        final Map<String, Object> requestBodyParams) {
        final String extensionId = extensionApiContext.extensionId();
        final SyndicateExtension extension = extensionService.findById(extensionId)
                .orElseThrow(() -> new IllegalStateException(String.format("Syndicate extension %s not found", extensionId)));
        final M3Result<Map<String, Object>> rawResult = clientFactory.syncClient(extension)
                .adminManager()
                .executeCommand(StaticPrincipal.getPrincipal(), ExecuteAdminCommandRequest.builder()
                        .withType("EXECUTE_API_ACTION")
                        .withParams(buildExtensionRequestParams(extensionApiContext, requestUrlParams, requestBodyParams))
                        .build());
        if (rawResult.getStatus() == ResultStatus.FAILED) {
            final String error = rawResult.getError();
            LOG.error("Extension action execution failed on extension {}: {}", extensionId, error);
            return new ApiResponse<>(null, rawResult.getStatusCode(), error);
        }
        return new ApiResponse<>(rawResult.getModel().get("items"), rawResult.getStatusCode(), null);
    }

    private Map<String, Object> buildExtensionRequestParams(final SyndicateExtensionApiContext extensionApiContext,
                                                            final Map<String, String> requestUrlParams,
                                                            final Map<String, Object> requestBodyParams) {
        return Map.of(
                "apiActionType", extensionApiContext.commandInfo().actionType(),
                "urlParams", requestUrlParams,
                "bodyParams", requestBodyParams
        );
    }
}
