package com.dummy.healthapp.model;

/**
 * Represents a patient record containing ePHI (electronic Protected Health Information).
 * Fields here map directly to columns in the patients table.
 */
public class Patient {

    private String patientId;
    private String fullName;
    private String socialSecurityNumber;
    private String diagnosis;
    private String assignedProviderId;

    public Patient(String patientId, String fullName, String socialSecurityNumber,
                   String diagnosis, String assignedProviderId) {
        this.patientId = patientId;
        this.fullName = fullName;
        this.socialSecurityNumber = socialSecurityNumber;
        this.diagnosis = diagnosis;
        this.assignedProviderId = assignedProviderId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getSocialSecurityNumber() {
        return socialSecurityNumber;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public String getAssignedProviderId() {
        return assignedProviderId;
    }
}
