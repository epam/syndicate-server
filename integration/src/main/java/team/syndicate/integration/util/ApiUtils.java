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

package team.syndicate.integration.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.util.AntPathMatcher;
import team.syndicate.integration.component.controller.ApiResponse;
import team.syndicate.management.constant.ApiConstants;
import team.syndicate.utils.JsonUtils;

import java.io.IOException;
import java.util.Arrays;

public final class ApiUtils {

    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();


    public static <T> ResponseEntity<ApiResponse<T>> convert(final ApiResponse<T> apiResponse) {
        return new ResponseEntity<>(apiResponse, null, apiResponse.getStatus());
    }

    public static <T> void populateResponse(final ApiResponse<T> apiResponse,
                                            final HttpServletResponse response) throws IOException {
        response.setContentType("application/json; charset=UTF-8");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setStatus(apiResponse.getStatus());
        response.getWriter().write(JsonUtils.convertToJson(apiResponse));
    }

    public static boolean isPublicEndpoint(final HttpServletRequest request) {
        final String requestUri = request.getServletPath();
        return Arrays.stream(ApiConstants.PUBLIC_URI_PATTERNS).anyMatch(pattern -> PATH_MATCHER.match(pattern, requestUri));
    }

    private ApiUtils() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }
}
