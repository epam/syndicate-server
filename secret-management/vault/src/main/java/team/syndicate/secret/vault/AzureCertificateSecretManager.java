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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.vault.core.VaultTemplate;
import org.springframework.vault.support.VaultResponse;
import team.syndicate.entity.db.application.Application;
import team.syndicate.secret.manager.IAzureCertificateSecretManager;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.CertificateEncodingException;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Map;

@Service
public class AzureCertificateSecretManager implements IAzureCertificateSecretManager {

    // --- Keystore ---
    private static final String KEYSTORE_TYPE = "PKCS12";
    // --- Algorithm names ---
    private static final String AES_ALGORITHM = "AES";
    private static final String RSA_ALGORITHM = "RSA";
    private static final String SHA1_ALGORITHM = "SHA-1";
    // --- Cipher transformations ---
    private static final String RSA_OAEP_CIPHER = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
    private static final String AES_KWP_CIPHER = "AESWrapPad";
    // --- Cipher parameters ---
    private static final int AES_KEY_SIZE = 256;
    private static final String OAEP_HASH = "SHA-256";
    private static final String MGF1_ALGORITHM = "MGF1";
    // --- Vault path patterns ---
    private static final String VAULT_WRAPPING_KEY_PATH = "%s/wrapping_key";
    private static final String VAULT_KEY_IMPORT_PATH = "%s/keys/%s/import";

    private final VaultTemplate vaultTemplate;
    private final String transitPath;

    @Autowired
    public AzureCertificateSecretManager(VaultTemplate vaultTemplate,
                                         @Value("${vault.transit.engine.path}") String transitPath) {
        this.vaultTemplate = vaultTemplate;
        this.transitPath = transitPath;
    }

    /**
     * Imports an RSA private key from a PKCS#12 (PFX) file into HashiCorp Vault Transit
     * using the BYOK (Bring Your Own Key) import mechanism.
     *
     * @param application the application whose certificate is being imported;
     *                    used to derive the Vault key name
     * @param base64Pfx   Base64-encoded PFX/PKCS#12 file containing the certificate and private key
     * @param password    password protecting the PFX file
     * @return {@link AzureTransitKeyInfo} containing the Vault key name and the certificate's
     * SHA-1 thumbprint (x5t, Base64Url-encoded without padding)
     * @throws Exception if PFX parsing, cryptographic operations, or Vault communication fails
     */
    @Override
    public AzureTransitKeyInfo importTransitKey(final Application application,
                                                final String base64Pfx,
                                                final String password) throws Exception {
        final String keyName = resolveKeyName(application);

        final PfxKeyData pfxKeyData = extractPfxKeyData(base64Pfx, password);
        final String thumbprint = calculateThumbprint(pfxKeyData.cert());
        final String vaultKeyType = resolveVaultKeyType(pfxKeyData.privateKey());

        final PublicKey vaultPubKey = fetchVaultWrappingKey();
        final SecretKey aesKey = generateAesKey();

        final byte[] wrappedAesKey = wrapAesKeyWithRsa(aesKey, vaultPubKey);
        final byte[] wrappedTargetKey = wrapPrivateKeyWithAes(pfxKeyData.privateKey(), aesKey);

        final String byokPayload = assembleByokPayload(wrappedAesKey, wrappedTargetKey);
        importToVaultTransit(keyName, byokPayload, vaultKeyType);

        return new AzureTransitKeyInfo(keyName, thumbprint);
    }

    /**
     * Parses a Base64-encoded PKCS#12 (PFX) file and extracts the first alias's
     * private key and certificate.
     *
     * @param base64Pfx Base64-encoded PFX bytes
     * @param password  password used to decrypt the PFX keystore and private key entry
     * @return {@link PfxKeyData} record holding the extracted {@link PrivateKey} and {@link X509Certificate}
     * @throws GeneralSecurityException if the keystore type is unsupported or decryption fails
     * @throws IOException              if reading the PFX byte stream fails
     */
    private PfxKeyData extractPfxKeyData(final String base64Pfx,
                                         final String password) throws GeneralSecurityException, IOException {
        final byte[] pfxBytes = Base64.getDecoder().decode(base64Pfx);
        final KeyStore ks = KeyStore.getInstance(KEYSTORE_TYPE);
        ks.load(new ByteArrayInputStream(pfxBytes), password.toCharArray());

        if (!ks.aliases().hasMoreElements()) {
            throw new IllegalArgumentException("PFX keystore contains no entries");
        }

        final String alias = ks.aliases().nextElement();
        final PrivateKey privateKey = (PrivateKey) ks.getKey(alias, password.toCharArray());
        final X509Certificate cert = (X509Certificate) ks.getCertificate(alias);
        return new PfxKeyData(privateKey, cert);
    }

    /**
     * Computes the SHA-1 thumbprint (x5t) of an X.509 certificate, encoded as
     * Base64Url without padding — matching the format used by Azure and JWT standards.
     *
     * @param cert the X.509 certificate to fingerprint
     * @return Base64Url-encoded (no padding) SHA-1 digest of the DER-encoded certificate
     * @throws NoSuchAlgorithmException     if SHA-1 is not available in the JVM
     * @throws CertificateEncodingException if the certificate cannot be DER-encoded
     */
    private String calculateThumbprint(X509Certificate cert) throws NoSuchAlgorithmException, CertificateEncodingException {
        final MessageDigest sha1 = MessageDigest.getInstance(SHA1_ALGORITHM);
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(sha1.digest(cert.getEncoded()));
    }

    /**
     * Determines the Vault Transit key type string for the given RSA private key
     * based on its modulus bit length (e.g., {@code "rsa-2048"}, {@code "rsa-4096"}).
     *
     * @param privateKey the RSA private key whose size is to be resolved
     * @return a Vault-compatible key type string in the format {@code "rsa-{bitLength}"}
     */
    private String resolveVaultKeyType(final PrivateKey privateKey) {
        if (privateKey instanceof RSAPrivateKey rsaKey) {
            final int keySize = rsaKey.getModulus().bitLength();
            return "rsa-" + keySize;
        }
        throw new IllegalArgumentException("Unsupported private key type: " + privateKey.getAlgorithm());
    }

    /**
     * Fetches Vault's one-time-use RSA wrapping public key from the Transit engine.
     *
     * <p>Vault exposes a unique wrapping key per import operation. The key is fetched
     * from the configured transit engine path using the {@code wrapping_key} endpoint.
     * The key is returned as a PEM-encoded RSA public key, which is stripped of headers
     * and decoded to a {@link PublicKey} instance.</p>
     *
     * @return the RSA {@link PublicKey} to be used for wrapping the ephemeral AES session key
     * @throws NoSuchAlgorithmException if RSA is not available in the JVM
     * @throws InvalidKeySpecException  if the decoded key bytes do not form a valid RSA public key
     */
    private PublicKey fetchVaultWrappingKey() throws NoSuchAlgorithmException, InvalidKeySpecException {
        final VaultResponse wrapKeyResp = vaultTemplate.read(String.format(VAULT_WRAPPING_KEY_PATH, transitPath));
        if (wrapKeyResp == null) {
            throw new IllegalStateException("Failed to fetch Vault wrapping key: empty response");
        }
        final Map<String, Object> data = wrapKeyResp.getData();
        if (data == null || !data.containsKey("public_key")) {
            throw new IllegalStateException("Failed to fetch Vault wrapping key");
        }

        final String pemPubKey = (String) data.get("public_key");
        final String pubKeyB64 = pemPubKey.replaceAll("-----[A-Z ]+-----", "")
                .replaceAll("\\s", "");
        final KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
        return keyFactory.generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(pubKeyB64)));
    }

    /**
     * Generates a fresh ephemeral AES-256 session key used solely to wrap the target
     * private key for a single BYOK import operation.
     *
     * @return a newly generated 256-bit {@link SecretKey} for AES
     * @throws NoSuchAlgorithmException if AES key generation is not supported by the JVM
     */
    private SecretKey generateAesKey() throws NoSuchAlgorithmException {
        final KeyGenerator keyGen = KeyGenerator.getInstance(AES_ALGORITHM);
        keyGen.init(AES_KEY_SIZE);
        return keyGen.generateKey();
    }

    /**
     * Wraps the ephemeral AES session key with Vault's RSA wrapping public key
     * using RSA-OAEP with SHA-256 as both the hash and MGF1 mask generation function.
     *
     * <p>This ensures only Vault, which holds the corresponding RSA private key,
     * can unwrap the AES session key and subsequently decrypt the target private key.</p>
     *
     * @param aesKey      the ephemeral AES-256 session key to wrap
     * @param vaultPubKey Vault's RSA public wrapping key
     * @return the RSA-OAEP encrypted bytes of the AES key
     * @throws GeneralSecurityException if encryption or parameter initialization fails
     */
    private byte[] wrapAesKeyWithRsa(SecretKey aesKey, PublicKey vaultPubKey) throws GeneralSecurityException {
        final OAEPParameterSpec oaepParams = new OAEPParameterSpec(
                OAEP_HASH, MGF1_ALGORITHM, MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT);
        final Cipher rsaCipher = Cipher.getInstance(RSA_OAEP_CIPHER);
        rsaCipher.init(Cipher.ENCRYPT_MODE, vaultPubKey, oaepParams);
        return rsaCipher.doFinal(aesKey.getEncoded());
    }

    /**
     * Wraps the target RSA private key using the AES-KWP (Key Wrap with Padding, RFC 5649)
     * algorithm with the provided AES session key.
     *
     * <p>AES-KWP is required by Vault's BYOK import protocol as it preserves key material
     * integrity and supports variable-length key data.</p>
     *
     * @param privateKey the RSA private key to wrap (the key being imported into Vault)
     * @param aesKey     the ephemeral AES-256 session key used for wrapping
     * @return the AES-KWP wrapped bytes of the private key
     * @throws GeneralSecurityException if the wrapping operation fails
     */
    private byte[] wrapPrivateKeyWithAes(PrivateKey privateKey, SecretKey aesKey) throws GeneralSecurityException {
        final Cipher kwpCipher = Cipher.getInstance(AES_KWP_CIPHER);
        kwpCipher.init(Cipher.WRAP_MODE, aesKey);
        return kwpCipher.wrap(privateKey);
    }

    /**
     * Assembles the final BYOK ciphertext payload by concatenating the RSA-wrapped AES key
     * and the AES-KWP-wrapped private key, then Base64-encoding the result.
     *
     * <p>Vault expects the ciphertext in the format:
     * {@code Base64( RSA-OAEP(AES-key) || AES-KWP(target-key) )}
     * as defined in the Vault Transit BYOK import specification.</p>
     *
     * @param wrappedAesKey    RSA-OAEP encrypted AES session key bytes
     * @param wrappedTargetKey AES-KWP wrapped private key bytes
     * @return Standard Base64-encoded concatenation of both wrapped blobs
     */
    private String assembleByokPayload(byte[] wrappedAesKey, byte[] wrappedTargetKey) {
        final byte[] byokPayload = new byte[wrappedAesKey.length + wrappedTargetKey.length];
        System.arraycopy(wrappedAesKey, 0, byokPayload, 0, wrappedAesKey.length);
        System.arraycopy(wrappedTargetKey, 0, byokPayload, wrappedAesKey.length, wrappedTargetKey.length);
        return Base64.getEncoder().encodeToString(byokPayload);
    }

    /**
     * Writes the BYOK ciphertext to Vault's Transit engine import endpoint,
     * registering the wrapped private key under the given key name.
     *
     * <p>The payload includes {@code allow_plaintext_backup: false} to enforce that
     * the key cannot be exported in plaintext, maintaining the security boundary.</p>
     *
     * @param keyName      the Vault Transit key name under which the key will be stored
     * @param ciphertext   Base64-encoded BYOK payload (wrapped AES key + wrapped private key)
     * @param vaultKeyType Vault key type string (e.g., {@code "rsa-2048"}, {@code "rsa-4096"})
     */
    private void importToVaultTransit(String keyName, String ciphertext, String vaultKeyType) {
        final Map<String, Object> importPayload = Map.of(
                "ciphertext", ciphertext,
                "type", vaultKeyType,
                "allow_plaintext_backup", false
        );
        final String endpoint = String.format(VAULT_KEY_IMPORT_PATH, transitPath, keyName);
        vaultTemplate.write(endpoint, importPayload);
    }

    private String resolveKeyName(final Application application) {
        return "azure-cert-" + application.getApplicationId();
    }

    /**
     * Immutable container for the private key and certificate extracted from a PFX file.
     *
     * @param privateKey the RSA private key extracted from the PKCS#12 keystore
     * @param cert       the X.509 certificate associated with the private key
     */
    private record PfxKeyData(PrivateKey privateKey, X509Certificate cert) {}

}
