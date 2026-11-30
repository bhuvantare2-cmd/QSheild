package com.qshield;

import com.qshield.model.AssetType;
import com.qshield.model.CryptoAsset;
import com.qshield.model.ExposureLevel;
import com.qshield.model.MigrationPriority;
import com.qshield.model.MigrationRecommendation;
import com.qshield.model.SensitivityLevel;
import com.qshield.service.AppContext;
import com.qshield.service.PqcRecommendationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for Module 5: PQC Migration Recommendation Engine & 7-Step Roadmap.
 */
class PqcRecommendationServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void recommendsPurposeMatchedPqcAndExplainsNonInterchangeability() {
        AppContext ctx = new AppContext(tempDir.resolve("qshield-rec.db"));
        PqcRecommendationService recService = ctx.getPqcRecommendationService();

        CryptoAsset tlsRsa = new CryptoAsset(
                1L, "AST-R1", "TLS Gateway", AssetType.TLS,
                "RSA-2048", 2048, "HTTPS key establishment",
                SensitivityLevel.CRITICAL, 15, ExposureLevel.PUBLIC, "Net", LocalDate.now(), ""
        );
        CryptoAsset signingEd = new CryptoAsset(
                2L, "AST-R2", "Code Signer", AssetType.DIGITAL_SIGNATURES,
                "Ed25519", 255, "Binary release signing",
                SensitivityLevel.HIGH, 10, ExposureLevel.PARTNER, "Eng", LocalDate.now(), ""
        );
        CryptoAsset aes128 = new CryptoAsset(
                3L, "AST-R3", "Legacy Vault", AssetType.ENCRYPTION,
                "AES-128", 128, "Field encryption",
                SensitivityLevel.HIGH, 12, ExposureLevel.INTERNAL, "Pay", LocalDate.now(), ""
        );

        List<MigrationRecommendation> recs = recService.generateRecommendations(
                List.of(aes128, signingEd, tlsRsa), 10
        );

        // Highest risk should sort first
        assertEquals("AST-R1", recs.get(0).getAssetCode());
        assertEquals(MigrationPriority.CRITICAL, recs.get(0).getSuggestedPriority());
        assertTrue(recs.get(0).getRecommendedTarget().contains("ML-KEM"));
        assertTrue(recs.get(0).getPurposeAndInterchangeabilityNote().contains("not a direct drop-in"));

        MigrationRecommendation edRec = recs.stream().filter(r -> r.getAssetCode().equals("AST-R2")).findFirst().orElseThrow();
        assertTrue(edRec.getRecommendedTarget().contains("ML-DSA"));
        assertTrue(edRec.getSizeAndPerformanceImpact().contains("larger"));

        MigrationRecommendation aesRec = recs.stream().filter(r -> r.getAssetCode().equals("AST-R3")).findFirst().orElseThrow();
        assertTrue(aesRec.getRecommendedTarget().contains("AES-256"));
    }

    @Test
    void providesCompleteSevenStepActionableRoadmap() {
        AppContext ctx = new AppContext(tempDir.resolve("qshield-roadmap.db"));
        var roadmap = ctx.getPqcRecommendationService().getActionableRoadmap();
        assertEquals(7, roadmap.size());
        assertEquals("Inventory", roadmap.get(0).phaseName());
        assertEquals("Continuous Monitoring", roadmap.get(6).phaseName());
    }
}
