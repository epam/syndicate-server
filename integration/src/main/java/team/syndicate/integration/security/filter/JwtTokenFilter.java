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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import team.syndicate.entity.security.Jwt;
import team.syndicate.integration.component.controller.ApiResponse;
import team.syndicate.integration.util.ApiUtils;
import team.syndicate.secret.exception.jwt.JwtTokenException;
import team.syndicate.secret.manager.IJwtManager;

import java.io.IOException;
import java.util.Collection;

@Component
public class JwtTokenFilter extends OncePerRequestFilter {

    private static final Logger LOG = LoggerFactory.getLogger(JwtTokenFilter.class);

    private final IJwtManager jwtManager;

    @Autowired
    public JwtTokenFilter(IJwtManager jwtManager) {
        this.jwtManager = jwtManager;
    }

    @Override
    protected void doFilterInternal(final HttpServletRequest request,
                                    final HttpServletResponse response,
                                    final FilterChain filterChain) throws ServletException, IOException {
        final String requestUri = request.getServletPath();
        final String method = request.getMethod();

        if (ApiUtils.isPublicEndpoint(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            LOG.warn("[AUTH] Missing or invalid Authorization header for {} {}", method, requestUri);
            ApiUtils.populateResponse(ApiResponse.notAuthorized("Missing or invalid Authorization header"), response);
            return;
        }

        final String token = authHeader.substring(7);
        try {
            final Jwt jwt = jwtManager.validate(token);
            final String userId = jwt.getSubject();
            final Collection<String> roles = jwt.getClaim("roles");
            LOG.debug("[AUTH] JWT validated successfully. Subject: {}, roles: {}", userId, roles);

            final UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    userId, null, roles.stream()
                    .map(SimpleGrantedAuthority::new)
                    .toList()
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);
        } catch (JwtTokenException e) {
            LOG.warn("[AUTH] JWT validation failed for {} {}: {}", method, requestUri, e.getMessage());
            SecurityContextHolder.clearContext();
            ApiUtils.populateResponse(ApiResponse.notAuthorized(e.getMessage()), response);
        } catch (Exception e) {
            LOG.error("[AUTH] Unexpected error during JWT validation for {} {}: {}", method, requestUri, e.getMessage());
            SecurityContextHolder.clearContext();
            ApiUtils.populateResponse(ApiResponse.notAuthorized("Unexpected error: " + e.getMessage()), response);
        }
    }
}
