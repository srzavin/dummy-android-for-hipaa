package com.dummy.healthapp.util;

import java.util.UUID;

/**
 * Tracks provider session state for ePHI-accessing screens, per
 * 164.312(a)(2)(iii) - Automatic Logoff.
 */
public final class SessionManager {

    private static final long INACTIVITY_TIMEOUT_MILLIS = 10 * 60 * 1000L; // 10 minutes

    private String sessionToken;
    private long lastActivityTimestamp;

    /**
     * HIPAA-GOOD (164.312(a)(2)(iii) - Automatic Logoff):
     * The session token is invalidated server-side (represented here by
     * clearing local state) once the inactivity window elapses, and every
     * ePHI-touching call must go through isSessionValid() first.
     */
    public boolean isSessionValid() {
        if (sessionToken == null) {
            return false;
        }
        long idleFor = System.currentTimeMillis() - lastActivityTimestamp;
        if (idleFor > INACTIVITY_TIMEOUT_MILLIS) {
            invalidateSession();
            return false;
        }
        return true;
    }

    public void recordActivity() {
        lastActivityTimestamp = System.currentTimeMillis();
    }

    public void invalidateSession() {
        this.sessionToken = null;
    }

    public void startSession(String userId) {
        this.sessionToken = UUID.randomUUID().toString();
        this.lastActivityTimestamp = System.currentTimeMillis();
    }

    /**
     * HIPAA-BAD (164.312(a)(2)(iii) - Automatic Logoff):
     * "Keep me signed in" issues a token with no expiry at all, so a lost or
     * stolen device stays authenticated to ePHI indefinitely with no
     * automatic logoff.
     */
    public String createNonExpiringRememberMeToken(String userId) {
        String token = "remember-" + userId + "-" + UUID.randomUUID();
        this.sessionToken = token;
        this.lastActivityTimestamp = Long.MAX_VALUE; // never considered idle
        return token;
    }
}
