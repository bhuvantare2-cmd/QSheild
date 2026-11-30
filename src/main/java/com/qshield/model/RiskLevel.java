package com.qshield.model;

/**
 * Explainable risk level bands derived from the 0-100 quantum risk score.
 */
public enum RiskLevel {
    LOW("Low", 0, 29),
    MODERATE("Moderate", 30, 54),
    HIGH("High", 55, 79),
    CRITICAL("Critical", 80, 100);

    private final String displayName;
    private final int minScore;
    private final int maxScore;

    RiskLevel(String displayName, int minScore, int maxScore) {
        this.displayName = displayName;
        this.minScore = minScore;
        this.maxScore = maxScore;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getMinScore() {
        return minScore;
    }

    public int getMaxScore() {
        return maxScore;
    }

    /**
     * Maps a 0-100 numerical score to its corresponding {@link RiskLevel}.
     *
     * @param score risk score clamped to [0, 100]
     * @return matching risk level
     */
    public static RiskLevel fromScore(int score) {
        if (score >= CRITICAL.minScore) {
            return CRITICAL;
        }
        if (score >= HIGH.minScore) {
            return HIGH;
        }
        if (score >= MODERATE.minScore) {
            return MODERATE;
        }
        return LOW;
    }

    public static RiskLevel fromString(String value) {
        if (value == null || value.isBlank()) {
            return MODERATE;
        }
        String normalized = value.trim();
        for (RiskLevel level : values()) {
            if (level.name().equalsIgnoreCase(normalized) || level.displayName.equalsIgnoreCase(normalized)) {
                return level;
            }
        }
        return MODERATE;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
