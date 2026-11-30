package com.qshield.model;

/**
 * Classifies how a cryptographic algorithm behaves under known quantum algorithmic models.
 */
public enum QuantumThreatCategory {
    SHOR_VULNERABLE(
            "Vulnerable to Shor's Algorithm",
            "Broken in polynomial time by a sufficiently large fault-tolerant quantum computer solving factoring or discrete logarithms.",
            48
    ),
    GROVER_IMPACTED(
            "Impacted by Grover's Algorithm",
            "Quadratic speedup reduces brute-force or preimage search security margin rather than causing a structural break; larger key/digest sizes preserve security margins.",
            16
    ),
    NIST_PQC_STANDARDIZED(
            "NIST-Standardized Post-Quantum",
            "Standardized post-quantum algorithm designed to resist known classical and quantum attacks; ongoing cryptanalysis and implementation hardening remain important.",
            6
    ),
    UNASSESSED(
            "Not Adequately Assessed",
            "Custom, legacy, or unrecognized algorithm whose quantum security posture cannot be verified from the QShield reference catalog.",
            35
    );

    private final String displayName;
    private final String summary;
    private final int baseAlgorithmRisk;

    QuantumThreatCategory(String displayName, String summary, int baseAlgorithmRisk) {
        this.displayName = displayName;
        this.summary = summary;
        this.baseAlgorithmRisk = baseAlgorithmRisk;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSummary() {
        return summary;
    }

    public int getBaseAlgorithmRisk() {
        return baseAlgorithmRisk;
    }

    public static QuantumThreatCategory fromString(String value) {
        if (value == null || value.isBlank()) {
            return UNASSESSED;
        }
        String normalized = value.trim();
        for (QuantumThreatCategory category : values()) {
            if (category.name().equalsIgnoreCase(normalized) || category.displayName.equalsIgnoreCase(normalized)) {
                return category;
            }
        }
        return UNASSESSED;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
