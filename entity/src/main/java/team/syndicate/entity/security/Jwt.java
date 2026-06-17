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

package team.syndicate.entity.security;

import com.fasterxml.jackson.annotation.JsonProperty;
import team.syndicate.utils.JsonUtils;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public final class Jwt {

    public static final String DELIMITER = ".";

    private final Header header;
    private final Map<String, Object> payload = new HashMap<>();
    private String signature;

    public Jwt(Header header) {
        this.header = header;
    }

    public String getSubject() {
        return (String) payload.get(JwtPayloadStandardField.SUBJECT.fieldName);
    }

    public Jwt withSubject(final String subject) {
        payload.put(JwtPayloadStandardField.SUBJECT.fieldName, subject);
        return this;
    }

    public long getIssuedAt() {
        return (long) payload.get(JwtPayloadStandardField.ISSUED_AT.fieldName);
    }

    public Jwt withIssuedAt(final long issuedAt) {
        payload.put(JwtPayloadStandardField.ISSUED_AT.fieldName, issuedAt);
        return this;
    }

    public long getExpirationTime() {
        return (long) payload.get(JwtPayloadStandardField.EXPIRATION_TIME.fieldName);
    }

    public Jwt withExpirationTime(final long expirationTime) {
        payload.put(JwtPayloadStandardField.EXPIRATION_TIME.fieldName, expirationTime);
        return this;
    }

    public <T> T getClaim(final String claimName) {
        return (T) payload.get(claimName);
    }

    public Jwt withClaim(final String claimName, final Object claimValue) {
        payload.put(claimName, claimValue);
        return this;
    }

    public Jwt withClaims(final Map<String, Object> claims) {
        payload.putAll(claims);
        return this;
    }

    public String getSignature() {
        return signature;
    }

    public Jwt withSignature(final String signature) {
        this.signature = signature;
        return this;
    }

    public String getToken() {
        return joinParts(encodeBase64Url(header), encodeBase64Url(payload), signature);
    }

    public String buildPayloadForSigning() {
        return joinParts(encodeBase64Url(header), encodeBase64Url(payload));
    }

    private String encodeBase64Url(final Object object) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(JsonUtils.convertToJson(object).getBytes());
    }

    private String joinParts(String... parts) {
        return String.join(DELIMITER, parts);
    }

    public record Header(@JsonProperty("alg") String algorithm, @JsonProperty("typ") String type) {}

    public enum JwtPayloadStandardField {
        SUBJECT("sub"), EXPIRATION_TIME("exp"), ISSUED_AT("iat");

        private final String fieldName;

        JwtPayloadStandardField(String fieldName) {
            this.fieldName = fieldName;
        }

        public String getFieldName() {
            return fieldName;
        }
    }
}


