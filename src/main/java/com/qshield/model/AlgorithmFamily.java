package com.qshield.model;

/**
 * Mathematical family of a cryptographic primitive.
 */
public enum AlgorithmFamily {
    RSA("RSA (Integer Factorization)"),
    ECC("Elliptic Curve Cryptography"),
    SYMMETRIC("Symmetric Block Cipher"),
    HASH("Cryptographic Hash Function"),
    LATTICE_KEM("Module-Lattice KEM (ML-KEM)"),
    LATTICE_SIGNATURE("Module-Lattice Signature (ML-DSA)"),
    HASH_BASED_SIGNATURE("Stateless Hash-Based Signature (SLH-DSA)"),
    OTHER("Other / Unclassified");

    private final String displayName;

    AlgorithmFamily(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static AlgorithmFamily fromString(String value) {
        if (value == null || value.isBlank()) {
            return OTHER;
        }
        String normalized = value.trim();
        for (AlgorithmFamily family : values()) {
            if (family.name().equalsIgnoreCase(normalized) || family.displayName.equalsIgnoreCase(normalized)) {
                return family;
            }
        }
        return OTHER;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
