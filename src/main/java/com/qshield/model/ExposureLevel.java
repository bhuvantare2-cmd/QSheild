package com.qshield.model;

/**
 * Network or operational accessibility of a cryptographic asset.
 */
public enum ExposureLevel {
    INTERNAL("Internal", 4),
    PARTNER("Partner / Restricted", 10),
    PUBLIC("Public / Internet-Facing", 16);

    private final String displayName;
    private final int riskWeight;

    ExposureLevel(String displayName, int riskWeight) {
        this.displayName = displayName;
        this.riskWeight = riskWeight;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getRiskWeight() {
        return riskWeight;
    }

    public static ExposureLevel fromString(String value) {
        if (value == null || value.isBlank()) {
            return INTERNAL;
        }
        String normalized = value.trim();
        for (ExposureLevel level : values()) {
            if (level.name().equalsIgnoreCase(normalized) || level.displayName.equalsIgnoreCase(normalized)) {
                return level;
            }
        }
        return INTERNAL;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
