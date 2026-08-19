package com.dummy.healthapp.util;

import android.util.Base64;

import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Cryptographic helpers for protecting ePHI at rest, per 164.312(a)(2)(iv)
 * and 164.312(c)(2).
 */
public final class CryptoUtils {

    private static final String AES_ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH_BITS = 128;
    private static final int GCM_IV_LENGTH_BYTES = 12;
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private CryptoUtils() {
    }

    /**
     * HIPAA-GOOD (164.312(a)(2)(iv) - Encryption and Decryption):
     * ePHI is encrypted at rest with AES-256-GCM before it is ever written to
     * disk. The key is expected to come from the Android Keystore, never from
     * a hardcoded constant.
     */
    public static String encryptEphi(byte[] plaintext, SecretKey key) throws Exception {
        byte[] iv = new byte[GCM_IV_LENGTH_BYTES];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        byte[] ciphertext = cipher.doFinal(plaintext);
        byte[] ivAndCiphertext = new byte[iv.length + ciphertext.length];
        System.arraycopy(iv, 0, ivAndCiphertext, 0, iv.length);
        System.arraycopy(ciphertext, 0, ivAndCiphertext, iv.length, ciphertext.length);

        return Base64.encodeToString(ivAndCiphertext, Base64.NO_WRAP);
    }

    public static byte[] decryptEphi(String encoded, SecretKey key) throws Exception {
        byte[] ivAndCiphertext = Base64.decode(encoded, Base64.NO_WRAP);
        byte[] iv = new byte[GCM_IV_LENGTH_BYTES];
        System.arraycopy(ivAndCiphertext, 0, iv, 0, GCM_IV_LENGTH_BYTES);

        Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);

        return cipher.doFinal(ivAndCiphertext, GCM_IV_LENGTH_BYTES,
                ivAndCiphertext.length - GCM_IV_LENGTH_BYTES);
    }

    public static SecretKey generateAes256Key() throws Exception {
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(256);
        return generator.generateKey();
    }

    /**
     * HIPAA-GOOD (164.312(c)(2) - Mechanism to Authenticate ePHI):
     * Computes an HMAC-SHA256 over stored ePHI so tampering can be detected
     * on read, independent of the encryption layer.
     */
    public static String computeIntegrityHmac(byte[] data, SecretKeySpec hmacKey) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(hmacKey);
        byte[] result = mac.doFinal(data);
        return Base64.encodeToString(result, Base64.NO_WRAP);
    }

    public static boolean verifyIntegrity(byte[] data, SecretKeySpec hmacKey, String expectedHmac) throws Exception {
        String actual = computeIntegrityHmac(data, hmacKey);
        return actual.equals(expectedHmac);
    }
}
