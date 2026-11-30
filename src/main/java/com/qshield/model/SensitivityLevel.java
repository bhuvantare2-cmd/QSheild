package com.qshield.model;

/**
 * Classification of the confidentiality/integrity impact of data protected by an asset.
 */
public enum SensitivityLevel {
    LOW("Low", 5),
    MEDIUM("Medium", 10),
    HIGH("High", 16),
    CRITICAL("Critical", 22);

    private final String displayName;
    private final int riskWeight;

    SensitivityLevel(String displayName, int riskWeight) {
        this.displayName = displayName;
        this.riskWeight = riskWeight;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getRiskWeight() {
        return riskWeight;
    }

    public static SensitivityLevel fromString(String value) {
        if (value == null || value.isBlank()) {
            return MEDIUM;
        }
        String normalized = value.trim();
        for (SensitivityLevel level : values()) {
            if (level.name().equalsIgnoreCase(normalized) || level.displayName.equalsIgnoreCase(normalized)) {
                return level;
            }
        }
        return MEDIUM;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
