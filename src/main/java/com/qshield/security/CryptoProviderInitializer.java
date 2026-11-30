package com.qshield.security;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.security.Provider;
import java.security.Security;

/**
 * Registers and inspects Java Cryptography Architecture (JCA) providers,
 * including Bouncy Castle, for algorithm verification and PQC capability checks.
 */
public final class CryptoProviderInitializer {

    private CryptoProviderInitializer() {
        // Utility class; not meant to be instantiated.
    }

    /**
     * Ensures the Bouncy Castle security provider is registered with JCA.
     * Calling this method multiple times is safe and idempotent.
     *
     * @return {@code true} if Bouncy Castle is registered and available
     */
    public static synchronized boolean ensureInitialized() {
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
        return isBouncyCastleAvailable();
    }

    /**
     * Checks whether the Bouncy Castle provider is currently registered in JCA.
     *
     * @return {@code true} if the BC provider is present
     */
    public static boolean isBouncyCastleAvailable() {
        return Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) != null;
    }

    /**
     * Returns a concise summary of the registered Bouncy Castle provider version,
     * or a status string if unavailable.
     *
     * @return provider status description
     */
    public static String getBouncyCastleStatus() {
        Provider provider = Security.getProvider(BouncyCastleProvider.PROVIDER_NAME);
        if (provider == null) {
            return "Not Registered";
        }
        return provider.getName() + " v" + provider.getVersionStr();
    }
}
