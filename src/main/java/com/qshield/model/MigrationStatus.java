package com.qshield.model;

/**
 * Migration workflow lifecycle statuses for Module 8 (Migration Planner).
 */
public enum MigrationStatus {
    NOT_STARTED("Not Started"),
    PLANNED("Planned"),
    IN_PROGRESS("In Progress"),
    TESTING("Testing"),
    COMPLETED("Completed");

    private final String displayName;

    MigrationStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static MigrationStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return NOT_STARTED;
        }
        String normalized = value.trim();
        for (MigrationStatus status : values()) {
            if (status.name().equalsIgnoreCase(normalized) || status.displayName.equalsIgnoreCase(normalized)) {
                return status;
            }
        }
        return NOT_STARTED;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
