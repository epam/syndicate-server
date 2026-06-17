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

package team.syndicate.integration.component.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import team.syndicate.entity.user.ApiUser;
import team.syndicate.integration.security.AccessSecretKeyAuthService;
import team.syndicate.integration.util.ApiUtils;
import team.syndicate.management.constant.ApiConstants;
import team.syndicate.secret.manager.IJwtManager;

@RestController
@RequestMapping(ApiConstants.AUTH_ROOT_PREFIX)
public class JwtAuthController {

    private static final Logger LOG = LoggerFactory.getLogger(JwtAuthController.class);

    private final AccessSecretKeyAuthService authService;
    private final IJwtManager jwtManager;

    @Autowired
    public JwtAuthController(AccessSecretKeyAuthService authService, IJwtManager jwtManager) {
        this.authService = authService;
        this.jwtManager = jwtManager;
    }

    @PostMapping(ApiConstants.AUTH_LOGIN)
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        ApiUser user = authService.authenticate(loginRequest.getAccessKey(), loginRequest.getSecretKey());
        String jwtToken = jwtManager.generateToken(user);
        final JwtResponse tokenResponse = new JwtResponse(jwtToken);
        return ApiUtils.convert(new ApiResponse<>(tokenResponse, HttpStatus.OK.value(), null));
    }

    public static class LoginRequest {
        private String accessKey;
        private String secretKey;

        public String getAccessKey() {
            return accessKey;
        }

        public void setAccessKey(String accessKey) {
            this.accessKey = accessKey;
        }

        public String getSecretKey() {
            return secretKey;
        }

        public void setSecretKey(String secretKey) {
            this.secretKey = secretKey;
        }
    }

    public record JwtResponse(String token) {}
}
