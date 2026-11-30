package com.qshield.database;

import com.qshield.model.AssetType;
import com.qshield.model.CryptoAsset;
import com.qshield.model.ExposureLevel;
import com.qshield.model.SensitivityLevel;

import java.time.LocalDate;
import java.util.List;

/**
 * Provides realistic initial cryptographic asset examples seeded once on first launch.
 */
public final class AssetSeedData {

    private AssetSeedData() {
    }

    public static List<CryptoAsset> buildInitialAssets() {
        LocalDate today = LocalDate.now();
        return List.of(
                new CryptoAsset(
                        0, "AST-0001", "External Customer TLS Gateway", AssetType.TLS,
                        "RSA-2048", 2048, "Public HTTPS TLS 1.2/1.3 certificate & key exchange",
                        SensitivityLevel.CRITICAL, 15, ExposureLevel.PUBLIC,
                        "Network Security", today.minusDays(14),
                        "Internet-facing ingress protecting PII and session tokens; high HNDL exposure."
                ),
                new CryptoAsset(
                        0, "AST-0002", "Site-to-Site Corporate VPN", AssetType.VPN,
                        "ECDH P-256", 256, "IKEv2 key agreement for branch office IPsec tunnels",
                        SensitivityLevel.HIGH, 10, ExposureLevel.PUBLIC,
                        "Infrastructure Ops", today.minusDays(12),
                        "Carries internal financial and HR traffic over public WAN links."
                ),
                new CryptoAsset(
                        0, "AST-0003", "Release Artifact Signing Service", AssetType.DIGITAL_SIGNATURES,
                        "Ed25519", 255, "Signing production container images and Windows installers",
                        SensitivityLevel.CRITICAL, 12, ExposureLevel.PARTNER,
                        "Platform Engineering", today.minusDays(10),
                        "Long-lived root verification keys embedded in enterprise clients."
                ),
                new CryptoAsset(
                        0, "AST-0004", "Customer EHR & PII Database", AssetType.DATABASE,
                        "AES-256", 256, "Transparent Data Encryption (TDE) at rest",
                        SensitivityLevel.CRITICAL, 25, ExposureLevel.INTERNAL,
                        "Data Engineering", today.minusDays(8),
                        "Symmetric storage encryption strong against Grover; verify KMS key-wrapping uses PQC."
                ),
                new CryptoAsset(
                        0, "AST-0005", "Legacy Payment Tokenization Vault", AssetType.ENCRYPTION,
                        "AES-128", 128, "Field-level encryption for archived billing records",
                        SensitivityLevel.HIGH, 12, ExposureLevel.INTERNAL,
                        "Payments Team", today.minusDays(6),
                        "Evaluate upgrading key size to AES-256 for multi-decade retention compliance."
                ),
                new CryptoAsset(
                        0, "AST-0006", "Federated OAuth2 Identity Provider", AssetType.AUTHENTICATION,
                        "ECDSA P-256", 256, "JWT access/ID token signing",
                        SensitivityLevel.HIGH, 5, ExposureLevel.PUBLIC,
                        "IAM Team", today.minusDays(5),
                        "Short-lived tokens reduce HNDL risk, but signing key compromise remains a future quantum risk."
                ),
                new CryptoAsset(
                        0, "AST-0007", "PQC Pilot Cloud KMS Ingress", AssetType.CLOUD,
                        "ML-KEM-768", 768, "Hybrid TLS + ML-KEM-768 key encapsulation pilot",
                        SensitivityLevel.HIGH, 15, ExposureLevel.PARTNER,
                        "Cloud Architecture", today.minusDays(3),
                        "NIST FIPS 203 pilot deployment validating handshake latency and MTU behavior."
                ),
                new CryptoAsset(
                        0, "AST-0008", "IoT Firmware Verification Pipeline", AssetType.IOT,
                        "ML-DSA-65", 65, "Post-quantum firmware boot signature verification",
                        SensitivityLevel.MEDIUM, 10, ExposureLevel.INTERNAL,
                        "Embedded Security", today.minusDays(1),
                        "Adopted NIST FIPS 204 for devices expected to remain deployed for 10+ years."
                )
        );
    }
}
