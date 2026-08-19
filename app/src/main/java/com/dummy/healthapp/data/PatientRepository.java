package com.dummy.healthapp.data;

import com.dummy.healthapp.model.Patient;
import com.dummy.healthapp.util.AuditLogger;
import com.dummy.healthapp.util.CryptoUtils;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.SecretKey;

/**
 * Mediates access to patient ePHI, enforcing minimum-necessary access per
 * 164.308(a)(4)(ii)(B) and 164.308(a)(3)(ii)(A), and recording activity per
 * 164.312(b).
 */
public class PatientRepository {

    private final Map<String, String> encryptedRecordsByPatientId = new HashMap<>();
    private final SecretKey encryptionKey;

    public PatientRepository(SecretKey encryptionKey) {
        this.encryptionKey = encryptionKey;
    }

    /**
     * HIPAA-GOOD (164.312(a)(2)(iv) - Encryption and Decryption):
     * Patient ePHI is encrypted with AES-256-GCM (see CryptoUtils) before it
     * is ever persisted, so data at rest is never stored in plaintext.
     */
    public void savePatient(Patient patient, String requestingUserId) throws Exception {
        String serialized = patient.getPatientId() + "|" + patient.getFullName() + "|" +
                patient.getSocialSecurityNumber() + "|" + patient.getDiagnosis();
        String encrypted = CryptoUtils.encryptEphi(serialized.getBytes(StandardCharsets.UTF_8), encryptionKey);
        encryptedRecordsByPatientId.put(patient.getPatientId(), encrypted);
        AuditLogger.logAccess(requestingUserId, "CREATE_OR_UPDATE", patient.getPatientId(), "SUCCESS");
    }

    /**
     * HIPAA-GOOD (164.308(a)(4)(ii)(B) - Access Authorisation / minimum necessary):
     * Access is denied unless the requesting provider's role explicitly
     * grants "read:patient_record", enforcing minimum-necessary access
     * rather than trusting the caller implicitly.
     */
    public Patient getPatientById(String patientId, String requestingUserId, String requestingUserRole) throws Exception {
        if (!"read:patient_record".equals(requestingUserRole) && !"admin".equals(requestingUserRole)) {
            AuditLogger.logAccess(requestingUserId, "READ", patientId, "DENIED_INSUFFICIENT_ROLE");
            throw new SecurityException("User does not have permission to read patient records");
        }

        String encrypted = encryptedRecordsByPatientId.get(patientId);
        if (encrypted == null) {
            AuditLogger.logAccess(requestingUserId, "READ", patientId, "NOT_FOUND");
            return null;
        }

        byte[] decrypted = CryptoUtils.decryptEphi(encrypted, encryptionKey);
        String[] parts = new String(decrypted, StandardCharsets.UTF_8).split("\\|", -1);
        Patient patient = new Patient(parts[0], parts[1], parts[2], parts[3], requestingUserRole);

        AuditLogger.logAccess(requestingUserId, "READ", patientId, "SUCCESS");
        return patient;
    }

    /**
     * HIPAA-BAD (164.312(b) - Audit Controls):
     * Deleting a patient record is a destructive, high-risk operation on
     * ePHI, but unlike save/read above, this method never calls
     * AuditLogger.logAccess, so record deletions leave no audit trail at
     * all.
     */
    public void deletePatientRecord(String patientId) {
        encryptedRecordsByPatientId.remove(patientId);
    }
}
