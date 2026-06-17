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

package team.syndicate.integration.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import team.syndicate.integration.component.controller.ApiResponse;
import team.syndicate.integration.util.ApiUtils;

import java.io.IOException;

@Component
public class RequestSizeFilter extends OncePerRequestFilter {

    private final long maxRequestSize;

    @Autowired
    public RequestSizeFilter(@Value("${server.servlet.max.request.size.mb:20}") long maxRequestSizeMb) {
        this.maxRequestSize = maxRequestSizeMb * 1024 * 1024;
    }

    @Override
    protected void doFilterInternal(final HttpServletRequest request,
                                    final HttpServletResponse response,
                                    final FilterChain filterChain) throws ServletException, IOException {
        final long contentLength = request.getContentLengthLong();
        if (contentLength > maxRequestSize) {
            ApiUtils.populateResponse(ApiResponse.voidResponse(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                            "Payload size exceeds the allowed limit of " + maxRequestSize + " bytes."),
                    response);
            return;
        }

        filterChain.doFilter(request, response);
    }
}
