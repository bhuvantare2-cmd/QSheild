package com.qshield.service;

import com.qshield.model.AlgorithmFamily;
import com.qshield.model.CryptoAlgorithm;
import com.qshield.model.CryptoPurpose;
import com.qshield.model.QuantumThreatCategory;
import com.qshield.repository.AlgorithmRepository;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Classifies cryptographic algorithms using QShield's NIST-backed SQLite catalog,
 * with transparent fallback classification for unrecognized or legacy algorithm strings.
 */
public class AlgorithmClassificationService {

    private final AlgorithmRepository algorithmRepository;

    public AlgorithmClassificationService(AlgorithmRepository algorithmRepository) {
        this.algorithmRepository = algorithmRepository;
    }

    public List<CryptoAlgorithm> getAllAlgorithms() {
        return algorithmRepository.findAll();
    }

    public List<CryptoAlgorithm> getAlgorithmsByThreat(QuantumThreatCategory category) {
        return algorithmRepository.findByThreatCategory(category);
    }

    /**
     * Finds a matching algorithm in the reference catalog or constructs a clearly labeled
     * classification entry (marking unknown primitives as {@link QuantumThreatCategory#UNASSESSED}).
     */
    public CryptoAlgorithm classify(String algorithmName, int keySize) {
        if (algorithmName == null || algorithmName.isBlank()) {
            return buildUnassessedFallback("Unspecified", keySize);
        }

        Optional<CryptoAlgorithm> exact = algorithmRepository.findByNameIgnoreCase(algorithmName.trim());
        if (exact.isPresent()) {
            return exact.get();
        }

        // Normalize common aliases before falling back
        String normalized = algorithmName.trim().toUpperCase(Locale.ROOT);
        if (normalized.contains("RSA")) {
            String candidate = keySize >= 4096 ? "RSA-4096" : (keySize >= 3072 ? "RSA-3072" : "RSA-2048");
            return algorithmRepository.findByNameIgnoreCase(candidate)
                    .orElseGet(() -> buildUnassessedFallback(algorithmName, keySize));
        }
        if (normalized.contains("ECDSA") && normalized.contains("384")) {
            return algorithmRepository.findByNameIgnoreCase("ECDSA P-384")
                    .orElseGet(() -> buildUnassessedFallback(algorithmName, keySize));
        }
        if (normalized.contains("ECDSA")) {
            return algorithmRepository.findByNameIgnoreCase("ECDSA P-256")
                    .orElseGet(() -> buildUnassessedFallback(algorithmName, keySize));
        }
        if (normalized.contains("ECDH")) {
            return algorithmRepository.findByNameIgnoreCase("ECDH P-256")
                    .orElseGet(() -> buildUnassessedFallback(algorithmName, keySize));
        }
        if (normalized.contains("ML-KEM")) {
            String candidate = keySize >= 1024 ? "ML-KEM-1024" : (keySize >= 768 ? "ML-KEM-768" : "ML-KEM-512");
            return algorithmRepository.findByNameIgnoreCase(candidate)
                    .orElseGet(() -> buildUnassessedFallback(algorithmName, keySize));
        }
        if (normalized.contains("ML-DSA")) {
            String candidate = keySize >= 87 ? "ML-DSA-87" : (keySize >= 65 ? "ML-DSA-65" : "ML-DSA-44");
            return algorithmRepository.findByNameIgnoreCase(candidate)
                    .orElseGet(() -> buildUnassessedFallback(algorithmName, keySize));
        }
        if (normalized.contains("SLH-DSA")) {
            return algorithmRepository.findByNameIgnoreCase("SLH-DSA-SHA2-128s")
                    .orElseGet(() -> buildUnassessedFallback(algorithmName, keySize));
        }

        return buildUnassessedFallback(algorithmName.trim(), keySize);
    }

    private CryptoAlgorithm buildUnassessedFallback(String name, int keySize) {
        return new CryptoAlgorithm(
                name,
                AlgorithmFamily.OTHER,
                CryptoPurpose.OTHER,
                keySize,
                0,
                "Classical security characteristics are not cataloged for '" + name + "'.",
                QuantumThreatCategory.UNASSESSED,
                "Perform manual cryptographic review and verify alignment with NIST-approved algorithms.",
                "Unassessed / Custom",
                "QShield could not match '" + name + "' against its verified NIST algorithm catalog. "
                        + "Unverified or proprietary algorithms require expert review and should not be assumed quantum-safe.",
                "Manual Security Architecture Review Required"
        );
    }
}
