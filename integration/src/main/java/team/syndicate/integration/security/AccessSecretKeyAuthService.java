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

package team.syndicate.integration.security;

import io.maestro3.sdk.v3.core.M3Credentials;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.permission.PermissionGroupMapping;
import team.syndicate.entity.db.user.User;
import team.syndicate.entity.user.ApiUser;
import team.syndicate.management.exception.api.AuthException;
import team.syndicate.management.service.IPermissionGroupMappingService;
import team.syndicate.management.service.IUserService;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class AccessSecretKeyAuthService {

    private static final Logger LOG = LoggerFactory.getLogger(AccessSecretKeyAuthService.class);

    private static final String INVALID_CREDENTIALS_MESSAGE = "Invalid credentials provided";

    private final IUserService userService;
    private final SdkCredentialsProvider sdkCredentialsProvider;
    private final IPermissionGroupMappingService permissionMappingService;

    @Autowired
    public AccessSecretKeyAuthService(IUserService userService,
                                      SdkCredentialsProvider sdkCredentialsProvider,
                                      IPermissionGroupMappingService permissionMappingService) {
        this.userService = userService;
        this.sdkCredentialsProvider = sdkCredentialsProvider;
        this.permissionMappingService = permissionMappingService;
    }

    public ApiUser authenticate(final String accessKey, final String secretKey) {
        LOG.debug("[AUTH] Authenticating user by accessKey: {}", accessKey);
        final Optional<User> userOptional = userService.findByAccessKey(accessKey);
        if (userOptional.isEmpty()) {
            LOG.warn("[AUTH] User not found by accessKey: {}. No User with matching principal/email in Users collection", accessKey);
            throw new AuthException(INVALID_CREDENTIALS_MESSAGE);
        }
        final User user = userOptional.get();
        LOG.debug("[AUTH] User found. ID: {}, email: {}", user.getId(), user.getEmail());

        final M3Credentials credentials = sdkCredentialsProvider.getCredentials(accessKey);
        if (!credentials.getSecretKey().equals(secretKey)) {
            LOG.warn("[AUTH] Secret key mismatch for accessKey: {}", accessKey);
            throw new AuthException(INVALID_CREDENTIALS_MESSAGE);
        }
        LOG.debug("[AUTH] Secret key verified for accessKey: {}", accessKey);

        final Optional<PermissionGroupMapping> mappingOptional = permissionMappingService.findByUser(user.getEmail());
        if (mappingOptional.isEmpty()) {
            LOG.warn("[AUTH] No PermissionGroupMapping found for user: {}. Roles will be empty", user.getEmail());
        }
        final List<String> roles = mappingOptional
                .map(PermissionGroupMapping::getPermissionGroups)
                .map(permissionGroups -> permissionGroups.stream()
                        .map(group -> "ROLE_" + group)
                        .toList())
                .orElse(Collections.emptyList());
        LOG.debug("[AUTH] Resolved roles for user {}: {}", user.getEmail(), roles);
        return new ApiUser()
                .withId(user.getId())
                .withAccessKey(accessKey)
                .withRoles(roles);
    }
}
