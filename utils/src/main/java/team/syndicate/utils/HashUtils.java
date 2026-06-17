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

package team.syndicate.utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class HashUtils {

    public static final String HMAC_SHA256_ALGORITHM = "HmacSHA256";

    private HashUtils() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }

    public static byte[] hmac(final String algorithm, final String secret, final String payload)
            throws NoSuchAlgorithmException, InvalidKeyException {
        final SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), algorithm);
        final Mac mac = Mac.getInstance(algorithm);
        mac.init(secretKeySpec);
        return mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
    }

    public static String hmacHex(final String algorithm, final String secret, final String payload) throws NoSuchAlgorithmException, InvalidKeyException {
        byte[] hmac = hmac(algorithm, secret, payload);
        return HexFormat.of().formatHex(hmac);
    }

    public static String calculateHash(final Object obj) throws NoSuchAlgorithmException {
        if (obj == null) {
            throw new IllegalArgumentException("Object cannot be null");
        }

        final String jsonString = JsonUtils.convertToJson(obj);
        final MessageDigest digest = MessageDigest.getInstance("SHA-256");
        final byte[] hashBytes = digest.digest(jsonString.getBytes(StandardCharsets.UTF_8));

        return HexFormat.of().formatHex(hashBytes);
    }
}
