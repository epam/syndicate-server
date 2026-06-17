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

package team.syndicate.secret.vault;

import com.fasterxml.jackson.core.type.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.vault.core.VaultTemplate;
import org.springframework.vault.core.VaultTransitOperations;
import org.springframework.vault.support.Plaintext;
import org.springframework.vault.support.Signature;
import team.syndicate.entity.security.Jwt;
import team.syndicate.entity.user.ApiUser;
import team.syndicate.secret.exception.jwt.InvalidClaimFormatException;
import team.syndicate.secret.exception.jwt.InvalidTokenException;
import team.syndicate.secret.exception.jwt.InvalidTokenFormatException;
import team.syndicate.secret.exception.jwt.InvalidTokenHeaderException;
import team.syndicate.secret.exception.jwt.MissingClaimException;
import team.syndicate.secret.exception.jwt.TokenExpiredException;
import team.syndicate.secret.exception.vault.VaultException;
import team.syndicate.secret.manager.IJwtManager;
import team.syndicate.utils.JsonUtils;

import java.util.Base64;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class JwtManager implements IJwtManager {

    private static final Logger LOG = LoggerFactory.getLogger(JwtManager.class);
    public static final String VAULT_ERROR_MESSAGE = "Failed to validate JWT token";

    private final VaultTransitOperations vaultTransitOperations;
    private final String vaultSignaturePrefix;
    private final String keyName;
    private final long expirationTime;
    private final Jwt.Header header;

    @Autowired
    public JwtManager(VaultTemplate vaultTemplate,
                      @Value("${vault.transit.engine.path}") String transitPath,
                      @Value("${vault.transit.signature.prefix}") String vaultSignaturePrefix,
                      @Value("${vault.jwt.key.name}") String keyName,
                      @Value("${vault.jwt.expiration.hours}") int expirationHours,
                      @Value("${vault.jwt.algorithm}") String algorithm,
                      @Value("${vault.jwt.type}") String tokenType) {
        this.vaultTransitOperations = vaultTemplate.opsForTransit(transitPath);
        this.vaultSignaturePrefix = vaultSignaturePrefix;
        this.keyName = keyName;
        this.expirationTime = TimeUnit.HOURS.toSeconds(expirationHours);
        this.header = new Jwt.Header(algorithm, tokenType);
    }

    @Override
    public String generateToken(final ApiUser apiUser) {
        final long now = getNowSeconds();
        final Jwt jwt = new Jwt(header)
                .withSubject(apiUser.getId())
                .withIssuedAt(now)
                .withExpirationTime(now + expirationTime)
                .withClaim("roles", Collections.unmodifiableList(apiUser.getRoles()));

        final Signature signature = vaultTransitOperations.sign(keyName, Plaintext.of(jwt.buildPayloadForSigning()));
        final String signatureString = convertToBase64UrlEncoded(signature);
        jwt.withSignature(signatureString);
        return jwt.getToken();
    }

    @Override
    public Jwt validate(final String token) {
        final String[] tokenSplit = token.split("\\" + Jwt.DELIMITER);
        if (tokenSplit.length != 3) {
            throw new InvalidTokenFormatException(String.format("Token must have 3 parts separated by '%s'", Jwt.DELIMITER));
        }

        final String tokenHeaderJson = new String(Base64.getUrlDecoder().decode(tokenSplit[0]));
        final Jwt.Header tokenHeader = JsonUtils.parseJson(tokenHeaderJson, Jwt.Header.class);
        if (!header.equals(tokenHeader)) {
            throw new InvalidTokenHeaderException("Invalid JWT token header");
        }

        final String tokenPayloadJson = new String(Base64.getUrlDecoder().decode(tokenSplit[1]));
        final Map<String, Object> tokenPayload = JsonUtils.parseJson(tokenPayloadJson, new TypeReference<>() {});
        validateTokenExpiration(tokenPayload);

        final String signature = vaultSignaturePrefix + convertToBase64Encoded(tokenSplit[2]);
        final boolean valid;
        try {
            valid = vaultTransitOperations.verify(keyName, Plaintext.of(String.join(Jwt.DELIMITER, tokenSplit[0], tokenSplit[1])), Signature.of(signature));
        } catch (Exception e) {
            LOG.error(VAULT_ERROR_MESSAGE, e);
            throw new VaultException(VAULT_ERROR_MESSAGE);
        }
        if (!valid) {
            throw new InvalidTokenException("Invalid JWT signature");
        }

        return new Jwt(tokenHeader)
                .withClaims(tokenPayload);
    }

    private static void validateTokenExpiration(final Map<String, Object> tokenPayload) {
        final Object expirationClaim = tokenPayload.get(Jwt.JwtPayloadStandardField.EXPIRATION_TIME.getFieldName());
        if (expirationClaim == null) {
            throw new MissingClaimException(String.format("Missing '%s' claim in JWT payload", Jwt.JwtPayloadStandardField.EXPIRATION_TIME.getFieldName()));
        }

        final long tokenExpiration;
        try {
            tokenExpiration = Long.parseLong(expirationClaim.toString());
        } catch (Exception e) {
            throw new InvalidClaimFormatException(String.format("Invalid '%s' claim format JWT payload", Jwt.JwtPayloadStandardField.EXPIRATION_TIME.getFieldName()));
        }

        if (tokenExpiration < getNowSeconds()) {
            throw new TokenExpiredException("JWT token expired at " + tokenExpiration);
        }
    }

    private static long getNowSeconds() {
        return TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis());
    }

    private String convertToBase64UrlEncoded(final Signature signature) {
        final String signatureString = signature.getSignature().replace(vaultSignaturePrefix, "");
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(Base64.getDecoder().decode(signatureString));
    }

    private static String convertToBase64Encoded(final String signature) {
        try {
            return Base64.getEncoder()
                    .encodeToString(Base64.getUrlDecoder().decode(signature));
        } catch (Exception e) {
            throw new InvalidTokenFormatException("Invalid JWT token signature format");
        }
    }
}
