package com.qshield.model;

/**
 * Primary cryptographic function performed by an algorithm or asset.
 */
public enum CryptoPurpose {
    KEY_ESTABLISHMENT("Key Establishment / Key Exchange"),
    PUBLIC_KEY_ENCRYPTION("Public-Key Encryption & Key Transport"),
    DIGITAL_SIGNATURE("Digital Signature"),
    SYMMETRIC_ENCRYPTION("Symmetric Encryption"),
    HASHING("Cryptographic Hashing / Integrity"),
    OTHER("Other / General");

    private final String displayName;

    CryptoPurpose(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static CryptoPurpose fromString(String value) {
        if (value == null || value.isBlank()) {
            return OTHER;
        }
        String normalized = value.trim();
        for (CryptoPurpose purpose : values()) {
            if (purpose.name().equalsIgnoreCase(normalized) || purpose.displayName.equalsIgnoreCase(normalized)) {
                return purpose;
            }
        }
        return OTHER;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
