package com.qshield.service;

import com.qshield.model.AlgorithmFamily;
import com.qshield.model.AssetType;
import com.qshield.model.CryptoAlgorithm;
import com.qshield.model.CryptoAsset;
import com.qshield.model.CryptoPurpose;
import com.qshield.model.ExposureLevel;
import com.qshield.model.MigrationPriority;
import com.qshield.model.MigrationRecommendation;
import com.qshield.model.QuantumThreatCategory;
import com.qshield.model.RiskAssessment;
import com.qshield.model.RiskLevel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Module 5: Post-Quantum Cryptography (PQC) Migration Recommendation Engine.
 *
 * <p>Generates tailored transition recommendations based on cryptographic purpose,
 * quantum threat classification, data lifetime, exposure, and migration complexity.
 * Explicitly avoids implying algorithms are simple drop-in replacements.</p>
 */
public class PqcRecommendationService {

    /**
     * Represents one step in QShield's 7-phase actionable PQC migration roadmap.
     */
    public record RoadmapStep(int stepNumber, String phaseName, String objective, String keyActivities) {
    }

    private final AlgorithmClassificationService classificationService;
    private final RiskAssessmentService riskAssessmentService;

    public PqcRecommendationService(
            AlgorithmClassificationService classificationService,
            RiskAssessmentService riskAssessmentService
    ) {
        this.classificationService = classificationService;
        this.riskAssessmentService = riskAssessmentService;
    }

    /**
     * Generates sorted migration recommendations for a list of assets (highest risk/priority first).
     */
    public List<MigrationRecommendation> generateRecommendations(List<CryptoAsset> assets, int horizonYears) {
        List<MigrationRecommendation> recommendations = new ArrayList<>();
        for (CryptoAsset asset : assets) {
            RiskAssessment assessment = riskAssessmentService.evaluate(asset, horizonYears);
            recommendations.add(recommendForAsset(asset, assessment));
        }
        recommendations.sort(Comparator
                .comparingInt(MigrationRecommendation::getRiskScore).reversed()
                .thenComparing(MigrationRecommendation::getAssetCode));
        return recommendations;
    }

    /**
     * Generates a single asset's PQC recommendation with full trade-off explanations.
     */
    public MigrationRecommendation recommendForAsset(CryptoAsset asset, RiskAssessment assessment) {
        CryptoAlgorithm alg = classificationService.classify(asset.getAlgorithm(), asset.getKeySize());
        String upperName = asset.getAlgorithm().toUpperCase(Locale.ROOT);

        MigrationRecommendation rec = new MigrationRecommendation();
        rec.setAssetId(asset.getId());
        rec.setAssetCode(asset.getAssetCode());
        rec.setAssetName(asset.getAssetName());
        rec.setCurrentAlgorithm(asset.getAlgorithm());
        rec.setCryptographicPurpose(alg.getPurpose());
        rec.setQuantumThreatCategory(alg.getQuantumThreatCategory());
        rec.setRiskLevel(assessment.getRiskLevel());
        rec.setRiskScore(assessment.getTotalScore());

        String complexity = estimateMigrationComplexity(asset, alg);
        rec.setMigrationComplexity(complexity);
        rec.setSuggestedPriority(derivePriority(assessment.getRiskLevel(), alg.getQuantumThreatCategory()));

        if (alg.getQuantumThreatCategory() == QuantumThreatCategory.NIST_PQC_STANDARDIZED) {
            populateAlreadyPqcGuidance(rec, alg);
        } else if (alg.getQuantumThreatCategory() == QuantumThreatCategory.UNASSESSED) {
            populateUnassessedGuidance(rec, asset);
        } else if (alg.getFamily() == AlgorithmFamily.RSA) {
            populateRsaGuidance(rec, asset);
        } else if (alg.getFamily() == AlgorithmFamily.ECC) {
            populateEccGuidance(rec, asset, alg);
        } else if (upperName.contains("AES-128") || (alg.getFamily() == AlgorithmFamily.SYMMETRIC && asset.getKeySize() <= 128)) {
            populateAes128Guidance(rec, asset);
        } else if (alg.getFamily() == AlgorithmFamily.SYMMETRIC) {
            populateAes256Guidance(rec);
        } else if (alg.getFamily() == AlgorithmFamily.HASH) {
            populateHashGuidance(rec, asset);
        } else {
            populateUnassessedGuidance(rec, asset);
        }

        return rec;
    }

    /**
     * Returns the standardized 7-step PQC migration roadmap defined in Module 5.
     */
    public List<RoadmapStep> getActionableRoadmap() {
        return List.of(
                new RoadmapStep(1, "Inventory",
                        "Discover and catalog all cryptographic algorithms, keys, certificates, and data lifetimes.",
                        "Maintain an up-to-date asset register (TLS, VPN, KMS, code signing, databases, IoT) with owners."),
                new RoadmapStep(2, "Risk Prioritization",
                        "Rank systems by quantum vulnerability, HNDL exposure, sensitivity, and data lifetime.",
                        "Prioritize Shor-vulnerable public-facing assets protecting long-lived confidential data first."),
                new RoadmapStep(3, "Preparation",
                        "Assess vendor roadmaps, crypto-agility gaps, and protocol/MTU constraints.",
                        "Audit libraries (JCA/Bouncy Castle, OpenSSL), certificate chain size limits, and hardware HSM support."),
                new RoadmapStep(4, "Pilot Implementation",
                        "Deploy hybrid or PQC algorithms (ML-KEM / ML-DSA) in isolated non-production environments.",
                        "Test hybrid TLS key exchange (e.g., X25519 + ML-KEM-768) and FIPS 204 signing pipelines."),
                new RoadmapStep(5, "Testing",
                        "Validate interoperability, latency, packet fragmentation, and backward compatibility.",
                        "Benchmark handshake CPU/bandwidth overhead and verify certificate parsing across client stacks."),
                new RoadmapStep(6, "Deployment",
                        "Roll out validated PQC/hybrid configurations in prioritized production waves.",
                        "Rotate keys/certificates, enforce crypto-agile configuration, and monitor error/fallback telemetry."),
                new RoadmapStep(7, "Continuous Monitoring",
                        "Track evolving NIST standards, cryptanalytic updates, and newly discovered assets.",
                        "Review NIST IR 8547 milestones, patch cryptographic providers, and re-score assets periodically.")
        );
    }

    private void populateRsaGuidance(MigrationRecommendation rec, CryptoAsset asset) {
        boolean isSignature = asset.getAssetType() == AssetType.DIGITAL_SIGNATURES
                || asset.getAssetType() == AssetType.AUTHENTICATION
                || asset.getUsage().toLowerCase(Locale.ROOT).contains("sign");

        if (isSignature) {
            rec.setRecommendedTarget("ML-DSA-65 (FIPS 204) or SLH-DSA (FIPS 205)");
            rec.setRationale("RSA signatures are vulnerable to Shor's algorithm. Evaluate ML-DSA-65 for general authentication/code signing, or SLH-DSA for conservative stateless root trust anchors.");
            rec.setPurposeAndInterchangeabilityNote("RSA signing must transition to a digital signature algorithm (ML-DSA / SLH-DSA), NOT ML-KEM (which is strictly for key establishment).");
            rec.setSizeAndPerformanceImpact("ML-DSA-65 public keys (1,952 B) and signatures (3,309 B) are substantially larger than RSA-2048 (256 B signatures), though signing/verification CPU speed is typically fast.");
        } else {
            String target = asset.getKeySize() >= 4096 ? "ML-KEM-1024" : "ML-KEM-768";
            rec.setRecommendedTarget(target + " (or Hybrid ECDH + " + target + ")");
            rec.setRationale("RSA key transport/exchange is broken by Shor's algorithm and directly exposed to Harvest Now, Decrypt Later attacks. Evaluate " + target + " (NIST FIPS 203).");
            rec.setPurposeAndInterchangeabilityNote("ML-KEM is a Key-Encapsulation Mechanism (KEM), not a direct drop-in replacement for arbitrary RSA encryption; pair it with symmetric AEAD (e.g., AES-256-GCM) or TLS 1.3 hybrid key exchange.");
            rec.setSizeAndPerformanceImpact(target + " uses 1,184-1,568 B public keys and 1,088-1,568 B ciphertexts (larger than RSA-2048's 256 B) with very fast lattice arithmetic.");
        }
        rec.setCompatibilityConsiderations("Verify TLS stacks, HSMs, X.509 parsers, and legacy clients support FIPS 203/204 OIDs and larger handshake/certificate payloads.");
    }

    private void populateEccGuidance(MigrationRecommendation rec, CryptoAsset asset, CryptoAlgorithm alg) {
        boolean isSignature = alg.getPurpose() == CryptoPurpose.DIGITAL_SIGNATURE
                || asset.getAssetType() == AssetType.DIGITAL_SIGNATURES
                || asset.getAssetType() == AssetType.AUTHENTICATION;

        if (isSignature) {
            String target = asset.getKeySize() >= 384 ? "ML-DSA-87" : "ML-DSA-65";
            rec.setRecommendedTarget(target + " (FIPS 204) or SLH-DSA (FIPS 205)");
            rec.setRationale(asset.getAlgorithm() + " relies on ECDLP and is vulnerable to Shor's algorithm. Evaluate " + target + " for high-throughput signing or SLH-DSA for hash-only root diversity.");
            rec.setPurposeAndInterchangeabilityNote("Signature schemes are not interchangeable with KEMs. Note also that ECDSA/Ed25519 deterministic/compact 64-byte signatures cannot fit in fixed small buffers once migrated.");
            rec.setSizeAndPerformanceImpact("Expect ~30x-50x larger signatures (2.4-4.6 KB for ML-DSA; 7.8-35+ KB for SLH-DSA) compared to 64-byte ECDSA/Ed25519 signatures.");
        } else {
            String target = asset.getKeySize() >= 384 ? "ML-KEM-1024" : "ML-KEM-768";
            rec.setRecommendedTarget("Hybrid " + asset.getAlgorithm() + " + " + target + " / " + target);
            rec.setRationale(asset.getAlgorithm() + " key agreement is vulnerable to Shor's algorithm, exposing captured sessions to HNDL decryption. Evaluate " + target + " (NIST FIPS 203).");
            rec.setPurposeAndInterchangeabilityNote("Unlike Diffie-Hellman (non-interactive shared secret derivation), ML-KEM uses explicit encapsulation/decapsulation messages in key establishment protocols.");
            rec.setSizeAndPerformanceImpact("Public keys/ciphertexts grow from 32-96 bytes (X25519/P-256) to ~1.1-1.6 KB, potentially requiring multiple TCP packets or UDP/IKEv2 fragmentation handling.");
        }
        rec.setCompatibilityConsiderations("Check peer/client support for IETF hybrid key exchange drafts, JWT token size limits, and IoT/VPN MTU fragmentation.");
    }

    private void populateAes128Guidance(MigrationRecommendation rec, CryptoAsset asset) {
        rec.setRecommendedTarget("Evaluate AES-256-GCM (NIST FIPS 197)");
        rec.setRationale("Grover's algorithm reduces AES-128's theoretical exhaustive key-search bound toward 2^64 quantum evaluations. For long-lived (" + asset.getDataLifetimeYears() + " yr) or high-sensitivity data, evaluate upgrading to AES-256.");
        rec.setPurposeAndInterchangeabilityNote("AES-128 and AES-256 share the same symmetric block cipher purpose and 128-bit block size, though key schedule rounds increase from 10 to 14 and key storage/KMS schemas must accommodate 256-bit keys.");
        rec.setSizeAndPerformanceImpact("Key size doubles (16 B to 32 B) with ~40% more block-cipher rounds; negligible impact on modern AES-NI/ARMv8 hardware, measurable on constrained IoT MCUs.");
        rec.setCompatibilityConsiderations("Confirm database column encryption wrappers, KMS key templates, and partner file-exchange specs accept 256-bit keys.");
    }

    private void populateAes256Guidance(MigrationRecommendation rec) {
        rec.setRecommendedTarget("Retain AES-256 (Verify PQC Key Wrapping)");
        rec.setRationale("AES-256 provides ~128-bit post-quantum brute-force resistance under Grover's bound and requires no symmetric cipher replacement—focus instead on ensuring its keys are not wrapped or exchanged via RSA/ECDH.");
        rec.setPurposeAndInterchangeabilityNote("Symmetric data-at-rest encryption remains effective against Shor's algorithm, but its security still collapses if key transport uses quantum-vulnerable asymmetric algorithms.");
        rec.setSizeAndPerformanceImpact("No algorithm change overhead; verify authenticated encryption modes (GCM/GCM-SIV) and key rotation hygiene.");
        rec.setCompatibilityConsiderations("Audit upstream KMS, TLS, and envelope-encryption key-wrapping layers for ML-KEM readiness.");
    }

    private void populateHashGuidance(MigrationRecommendation rec, CryptoAsset asset) {
        boolean isSha256 = asset.getAlgorithm().toUpperCase(Locale.ROOT).contains("256");
        rec.setRecommendedTarget(isSha256 ? "Evaluate SHA-384 / SHA-512 for Long-Term Uses" : "Retain SHA-384 / SHA-512");
        rec.setRationale(isSha256
                ? "SHA-256 retains ~128-bit Grover preimage resistance, while theoretical quantum collision search sits near 2^85. Evaluate SHA-384/SHA-512 where high long-term collision margins or CNSA 2.0 alignment apply."
                : "SHA-384 and SHA-512 provide strong post-quantum preimage and collision margins under Grover's model.");
        rec.setPurposeAndInterchangeabilityNote("Hash functions provide integrity digests and KDF building blocks; changing digest length affects signature padding, HMAC tags, and stored checksum column widths.");
        rec.setSizeAndPerformanceImpact("SHA-384/SHA-512 digests are 48-64 bytes (vs. 32 bytes for SHA-256) and are often as fast or faster on 64-bit CPUs.");
        rec.setCompatibilityConsiderations("Ensure downstream signature algorithms (ML-DSA / SLH-DSA) and protocol transcript hashes agree on the selected digest.");
    }

    private void populateAlreadyPqcGuidance(MigrationRecommendation rec, CryptoAlgorithm alg) {
        rec.setRecommendedTarget("Maintain " + alg.getName() + " & Crypto-Agility");
        rec.setRationale("Asset already uses a NIST-standardized PQC algorithm (" + alg.getStandardizationStatus() + "). Note that PQC standards are not immune to implementation bugs or future cryptanalysis—maintain agility.");
        rec.setPurposeAndInterchangeabilityNote("Keep clear separation between KEMs (FIPS 203) and signatures (FIPS 204/205), and monitor hybrid vs. pure-PQC interoperability profiles.");
        rec.setSizeAndPerformanceImpact("Continue profiling handshake latency, certificate chain sizes, and library memory usage in production.");
        rec.setCompatibilityConsiderations("Track Bouncy Castle / OpenSSL / OS provider security updates and NIST implementation guidance.");
    }

    private void populateUnassessedGuidance(MigrationRecommendation rec, CryptoAsset asset) {
        rec.setRecommendedTarget("Manual Review -> Transition to NIST Approved PQC");
        rec.setRationale("Algorithm '" + asset.getAlgorithm() + "' is not in QShield's verified NIST catalog and cannot be assumed quantum-safe.");
        rec.setPurposeAndInterchangeabilityNote("Identify whether the asset performs key establishment, signing, symmetric encryption, or hashing before selecting ML-KEM, ML-DSA/SLH-DSA, or AES-256.");
        rec.setSizeAndPerformanceImpact("Unknown until underlying primitive and protocol framing are documented.");
        rec.setCompatibilityConsiderations("Inventory exact library implementations and replace proprietary or legacy ciphers with standardized NIST primitives.");
    }

    private String estimateMigrationComplexity(CryptoAsset asset, CryptoAlgorithm alg) {
        if (alg.getQuantumThreatCategory() == QuantumThreatCategory.NIST_PQC_STANDARDIZED) {
            return "Low (Ongoing Maintenance)";
        }
        if (asset.getAssetType() == AssetType.IOT || asset.getAssetType() == AssetType.VPN || asset.getAssetType() == AssetType.TLS) {
            return asset.getExposureLevel() == ExposureLevel.PUBLIC ? "High (External Interop & Protocol Sizing)" : "Moderate-High";
        }
        if (alg.getFamily() == AlgorithmFamily.SYMMETRIC || alg.getFamily() == AlgorithmFamily.HASH) {
            return "Moderate (Schema & Key Rotation)";
        }
        return "Moderate";
    }

    private MigrationPriority derivePriority(RiskLevel riskLevel, QuantumThreatCategory threat) {
        if (threat == QuantumThreatCategory.NIST_PQC_STANDARDIZED) {
            return MigrationPriority.LOW;
        }
        return switch (riskLevel) {
            case CRITICAL -> MigrationPriority.CRITICAL;
            case HIGH -> MigrationPriority.HIGH;
            case MODERATE -> MigrationPriority.MEDIUM;
            case LOW -> MigrationPriority.LOW;
        };
    }
}
