package com.dummy.healthapp.model;

/**
 * A single entry in the ePHI access audit trail.
 * Maps to control 164.312(b) - Audit Controls.
 */
public class AuditLogEntry {

    private final long timestampEpochMillis;
    private final String userId;
    private final String action;
    private final String objectId;
    private final String outcome;

    public AuditLogEntry(long timestampEpochMillis, String userId, String action,
                          String objectId, String outcome) {
        this.timestampEpochMillis = timestampEpochMillis;
        this.userId = userId;
        this.action = action;
        this.objectId = objectId;
        this.outcome = outcome;
    }

    public long getTimestampEpochMillis() {
        return timestampEpochMillis;
    }

    public String getUserId() {
        return userId;
    }

    public String getAction() {
        return action;
    }

    public String getObjectId() {
        return objectId;
    }

    public String getOutcome() {
        return outcome;
    }

    @Override
    public String toString() {
        return timestampEpochMillis + "|" + userId + "|" + action + "|" + objectId + "|" + outcome;
    }
}
