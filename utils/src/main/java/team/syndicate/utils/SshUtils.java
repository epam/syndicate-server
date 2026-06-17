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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

public final class SshUtils {

    private static final String SSH_RSA_PREFIX = "ssh-rsa";
    private static final String PRIVATE_KEY_HEADER = "-----BEGIN PRIVATE KEY-----";
    private static final String PRIVATE_KEY_FOOTER = "-----END PRIVATE KEY-----";

    private SshUtils() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }

    public static KeyPair generateSshKey() throws NoSuchAlgorithmException {
        final KeyPairGenerator generator;
        generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    public static String getPublicPart(final RSAPublicKey publicKey) throws IOException {
        final byte[] encoded = encodePublicKey(publicKey);
        return String.join(" ", SSH_RSA_PREFIX, Base64.getEncoder().encodeToString(encoded));
    }

    public static String getPrivatePart(final RSAPrivateKey privateKey) throws IOException {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            writeln(PRIVATE_KEY_HEADER.getBytes(), outputStream);
            final byte[] encodedPrivatePart = Base64.getEncoder().encode(privateKey.getEncoded());
            final int rowCount = encodedPrivatePart.length / 64 + 1;
            final ByteBuffer byteBuffer = ByteBuffer.wrap(encodedPrivatePart);
            byte[] buffer = new byte[64];
            for (int i = 1; i < rowCount; i++) {
                byteBuffer.get(buffer, 0, 64);
                writeln(buffer, outputStream);
            }
            final int remainingSize = byteBuffer.capacity() - byteBuffer.position();
            buffer = new byte[remainingSize];
            byteBuffer.get(buffer, 0, remainingSize);
            writeln(buffer, outputStream);
            outputStream.write(PRIVATE_KEY_FOOTER.getBytes());
            return outputStream.toString();
        }
    }

    private static byte[] encodePublicKey(final RSAPublicKey publicKey) throws IOException {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            // encode 'ssh-rsa' prefix
            byte[] data = SSH_RSA_PREFIX.getBytes();
            encodeData(data, outputStream);
            // encode public exponent
            final BigInteger publicExponent = publicKey.getPublicExponent();
            data = publicExponent.toByteArray();
            encodeData(data, outputStream);
            // encode modulus
            final BigInteger modulus = publicKey.getModulus();
            data = modulus.toByteArray();
            encodeData(data, outputStream);

            return outputStream.toByteArray();
        }
    }

    private static void encodeData(final byte[] data, final OutputStream outputStream) throws IOException {
        writeUnsignedInt32bit(data.length, outputStream);
        outputStream.write(data);
    }

    private static void writeUnsignedInt32bit(final int value, final OutputStream outputStream) throws IOException {
        byte[] tmp = new byte[]{
                (byte) (value >> 24),
                (byte) (value >> 16),
                (byte) (value >> 8),
                (byte) value
        };
//        ByteBuffer.allocate(4).putInt(value).array();
        outputStream.write(tmp);
    }

    private static void writeln(final byte[] data, final OutputStream outputStream) throws IOException {
        outputStream.write(data);
        outputStream.write(System.lineSeparator().getBytes());
    }
}
