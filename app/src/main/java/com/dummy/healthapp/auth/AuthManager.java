package com.dummy.healthapp.auth;

import com.dummy.healthapp.util.AuditLogger;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.HashSet;
import java.util.Set;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Handles provider authentication and authorisation for ePHI systems, per
 * 164.312(d), 164.312(a)(2)(i) and 164.312(a)(2)(ii).
 */
public final class AuthManager {

    /**
     * HIPAA-BAD (secrets management / 164.312(a)(2)(iv) key management):
     * A third-party API key is hardcoded directly in source, so it ships in
     * the APK, is visible to anyone who decompiles it, and cannot be
     * rotated without a new release.
     */
    private static final String LAB_RESULTS_API_KEY = "sk_live_4f8b2c9a1d7e6f0a3b5c8d9e2f1a0b7c";

    private static final Set<String> REGISTERED_USER_IDS = new HashSet<>();

    /**
     * HIPAA-GOOD (164.312(d) - Person or Entity Authentication):
     * Passwords are hashed with PBKDF2WithHmacSHA256, a per-user random salt,
     * and a high iteration count. The raw password is never stored or
     * compared directly.
     */
    public String hashPassword(char[] password, byte[] salt) throws Exception {
        KeySpec spec = new PBEKeySpec(password, salt, 210_000, 256);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] hash = factory.generateSecret(spec).getEncoded();
        return bytesToHex(hash);
    }

    public byte[] generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    /**
     * HIPAA-BAD (164.312(d) - Person or Entity Authentication):
     * A legacy code path still hashes passwords with MD5, a broken algorithm
     * that is not an approved one-way hash for HIPAA systems and is
     * vulnerable to fast brute-force and rainbow-table attacks.
     */
    public String hashPasswordLegacyMd5(String password) throws Exception {
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] digest = md5.digest(password.getBytes());
        return bytesToHex(digest);
    }

    /**
     * HIPAA-GOOD (164.312(a)(2)(i) - Unique User Identification):
     * Registration rejects any username that is already assigned, so no two
     * workforce members can ever share one identity into ePHI systems.
     */
    public boolean registerUser(String proposedUserId) {
        if (REGISTERED_USER_IDS.contains(proposedUserId)) {
            return false;
        }
        REGISTERED_USER_IDS.add(proposedUserId);
        return true;
    }

    /**
     * HIPAA-BAD (164.312(a)(2)(i) - Unique User Identification):
     * A generic shared "admin"/"guest" account is hardcoded as a backdoor
     * that bypasses per-user identification entirely, so ePHI access via
     * this account cannot be attributed to an individual.
     */
    public boolean loginWithSharedBackdoorAccount(String username, String password) {
        if ("admin".equals(username) && "guest".equals(password)) {
            return true;
        }
        return false;
    }

    /**
     * HIPAA-GOOD (164.312(a)(2)(ii) - Emergency Access Procedure):
     * Break-glass access requires a documented justification, is granted for
     * a strictly bounded window, and is logged so it can be reviewed after
     * the fact.
     */
    public String grantEmergencyAccess(String userId, String justification) {
        if (justification == null || justification.trim().isEmpty()) {
            throw new IllegalArgumentException("Emergency access requires documented justification");
        }
        String token = "break-glass-" + userId + "-" + System.currentTimeMillis();
        AuditLogger.logAccess(userId, "EMERGENCY_ACCESS_GRANTED", justification, "SUCCESS");
        return token;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
