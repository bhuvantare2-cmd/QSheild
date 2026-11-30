package com.qshield.model;

/**
 * Categories of cryptographic assets tracked in QShield inventory.
 */
public enum AssetType {
    ENCRYPTION("Encryption"),
    DIGITAL_SIGNATURES("Digital Signatures"),
    KEY_EXCHANGE("Key Exchange"),
    AUTHENTICATION("Authentication"),
    VPN("VPN"),
    TLS("TLS"),
    DATABASE("Database"),
    IOT("IoT"),
    CLOUD("Cloud"),
    OTHER("Other");

    private final String displayName;

    AssetType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Parses an enum constant from either its name or display label.
     *
     * @param value stored or user-entered string
     * @return matching {@link AssetType}, defaulting to {@link #OTHER}
     */
    public static AssetType fromString(String value) {
        if (value == null || value.isBlank()) {
            return OTHER;
        }
        String normalized = value.trim();
        for (AssetType type : values()) {
            if (type.name().equalsIgnoreCase(normalized) || type.displayName.equalsIgnoreCase(normalized)) {
                return type;
            }
        }
        return OTHER;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
