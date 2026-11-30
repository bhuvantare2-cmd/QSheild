package com.qshield.model;

/**
 * Priority tiers used when scheduling PQC migration work items.
 */
public enum MigrationPriority {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    CRITICAL("Critical");

    private final String displayName;

    MigrationPriority(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static MigrationPriority fromString(String value) {
        if (value == null || value.isBlank()) {
            return MEDIUM;
        }
        String normalized = value.trim();
        for (MigrationPriority priority : values()) {
            if (priority.name().equalsIgnoreCase(normalized) || priority.displayName.equalsIgnoreCase(normalized)) {
                return priority;
            }
        }
        return MEDIUM;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
