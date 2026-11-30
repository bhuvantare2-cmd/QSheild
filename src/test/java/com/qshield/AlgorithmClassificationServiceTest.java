package com.qshield;

import com.qshield.model.AlgorithmFamily;
import com.qshield.model.CryptoAlgorithm;
import com.qshield.model.QuantumThreatCategory;
import com.qshield.service.AlgorithmClassificationService;
import com.qshield.service.AppContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies the NIST-aligned cryptographic algorithm catalog and classification logic.
 */
class AlgorithmClassificationServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void catalogIncludesAllRequiredClassicalAndPostQuantumAlgorithms() {
        AppContext ctx = new AppContext(tempDir.resolve("qshield-alg.db"));
        AlgorithmClassificationService service = ctx.getAlgorithmClassificationService();

        List<CryptoAlgorithm> catalog = service.getAllAlgorithms();
        Set<String> names = catalog.stream().map(CryptoAlgorithm::getName).collect(Collectors.toSet());

        List<String> required = List.of(
                "RSA-2048", "RSA-3072", "RSA-4096",
                "ECC P-256", "ECC P-384", "ECDSA P-256", "ECDSA P-384",
                "ECDH P-256", "X25519", "Ed25519",
                "AES-128", "AES-256", "SHA-256", "SHA-384", "SHA-512",
                "ML-KEM-512", "ML-KEM-768", "ML-KEM-1024",
                "ML-DSA-44", "ML-DSA-65", "ML-DSA-87",
                "SLH-DSA-SHA2-128s", "SLH-DSA-SHA2-192f", "SLH-DSA-SHAKE-256s"
        );
        for (String algName : required) {
            assertTrue(names.contains(algName), "Missing required algorithm in catalog: " + algName);
        }
    }

    @Test
    void distinguishesShorGroverNistPqcAndUnassessedAlgorithms() {
        AppContext ctx = new AppContext(tempDir.resolve("qshield-classify.db"));
        AlgorithmClassificationService service = ctx.getAlgorithmClassificationService();

        assertEquals(QuantumThreatCategory.SHOR_VULNERABLE,
                service.classify("RSA-2048", 2048).getQuantumThreatCategory());
        assertEquals(QuantumThreatCategory.SHOR_VULNERABLE,
                service.classify("Ed25519", 255).getQuantumThreatCategory());

        assertEquals(QuantumThreatCategory.GROVER_IMPACTED,
                service.classify("AES-256", 256).getQuantumThreatCategory());
        assertEquals(QuantumThreatCategory.GROVER_IMPACTED,
                service.classify("SHA-256", 256).getQuantumThreatCategory());

        assertEquals(QuantumThreatCategory.NIST_PQC_STANDARDIZED,
                service.classify("ML-KEM-768", 768).getQuantumThreatCategory());
        assertEquals(AlgorithmFamily.LATTICE_SIGNATURE,
                service.classify("ML-DSA-65", 65).getFamily());

        assertEquals(QuantumThreatCategory.UNASSESSED,
                service.classify("Custom-Proprietary-Cipher", 128).getQuantumThreatCategory());
    }
}
