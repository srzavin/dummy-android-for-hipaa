package com.dummy.healthapp.util;

import android.util.Log;

import com.dummy.healthapp.model.AuditLogEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * Central place for recording ePHI access activity, per
 * 164.312(b) - Audit Controls and 164.308(a)(1)(ii)(D).
 */
public final class AuditLogger {

    private static final String TAG = "HealthApp";
    private static final List<AuditLogEntry> AUDIT_TRAIL = new ArrayList<>();

    private AuditLogger() {
    }

    /**
     * HIPAA-GOOD (164.312(b) - Audit Controls):
     * Every ePHI access is recorded with timestamp, user, action, object and
     * outcome, and written to the append-only audit trail (backed by a
     * write-once store in a real deployment, forwarded to the SIEM).
     */
    public static void logAccess(String userId, String action, String patientId, String outcome) {
        AuditLogEntry entry = new AuditLogEntry(System.currentTimeMillis(), userId, action, patientId, outcome);
        AUDIT_TRAIL.add(entry);
        Log.i(TAG, "AUDIT " + entry.toString());
    }

    public static List<AuditLogEntry> getAuditTrail() {
        return AUDIT_TRAIL;
    }

    /**
     * HIPAA-BAD (164.308(a)(5)(ii)(D) - Password Management / no ePHI in logs):
     * This debug helper logs the patient's raw SSN and diagnosis in plaintext
     * to logcat, which is readable by any app with READ_LOGS on rooted
     * devices and is retained in crash-reporting log captures.
     */
    public static void debugLogPatientDetails(String patientName, String ssn, String diagnosis) {
        Log.d(TAG, "Loaded patient=" + patientName + " ssn=" + ssn + " diagnosis=" + diagnosis);
    }
}
