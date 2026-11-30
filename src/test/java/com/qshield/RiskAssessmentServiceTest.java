package com.qshield;

import com.qshield.model.AssetType;
import com.qshield.model.CryptoAsset;
import com.qshield.model.ExposureLevel;
import com.qshield.model.QuantumThreatCategory;
import com.qshield.model.RiskAssessment;
import com.qshield.model.RiskLevel;
import com.qshield.model.SensitivityLevel;
import com.qshield.service.AppContext;
import com.qshield.service.RiskAssessmentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for Module 3: Explainable Quantum Risk Assessment Engine.
 */
class RiskAssessmentServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void shorVulnerablePublicLongLifetimeScoresCriticalAndExceedsPqc() {
        AppContext ctx = new AppContext(tempDir.resolve("qshield-risk.db"));
        RiskAssessmentService engine = ctx.getRiskAssessmentService();

        CryptoAsset rsaPublic = new CryptoAsset(
                1L, "AST-T1", "Public TLS Gateway", AssetType.TLS,
                "RSA-2048", 2048, "Public HTTPS endpoint",
                SensitivityLevel.CRITICAL, 15, ExposureLevel.PUBLIC,
                "NetSec", LocalDate.now(), ""
        );
        CryptoAsset aesInternal = new CryptoAsset(
                2L, "AST-T2", "Archive DB", AssetType.DATABASE,
                "AES-256", 256, "Data at rest",
                SensitivityLevel.HIGH, 10, ExposureLevel.INTERNAL,
                "Data", LocalDate.now(), ""
        );
        CryptoAsset pqcPilot = new CryptoAsset(
                3L, "AST-T3", "PQC Gateway", AssetType.CLOUD,
                "ML-KEM-768", 768, "Hybrid key establishment",
                SensitivityLevel.HIGH, 15, ExposureLevel.PARTNER,
                "Cloud", LocalDate.now(), ""
        );

        RiskAssessment rsaResult = engine.evaluate(rsaPublic, 10);
        RiskAssessment aesResult = engine.evaluate(aesInternal, 10);
        RiskAssessment pqcResult = engine.evaluate(pqcPilot, 10);

        assertEquals(RiskLevel.CRITICAL, rsaResult.getRiskLevel());
        assertTrue(rsaResult.getTotalScore() >= 80 && rsaResult.getTotalScore() <= 100);
        assertTrue(rsaResult.getHndlBonusScore() > 0, "Public long-lived Shor asset should incur HNDL urgency");
        assertTrue(rsaResult.getTotalScore() > aesResult.getTotalScore());
        assertTrue(aesResult.getTotalScore() > pqcResult.getTotalScore());
        assertEquals(RiskLevel.LOW, pqcResult.getRiskLevel());
        assertTrue(pqcResult.getTotalScore() > 0, "PQC assets still retain baseline operational/agility score");
        assertTrue(rsaResult.getExplanation().contains("not a probability of attack"));
    }

    @Test
    void unrecognizedAlgorithmIsFlaggedUnassessedAndScoresPersisted() {
        AppContext ctx = new AppContext(tempDir.resolve("qshield-risk-persist.db"));
        RiskAssessmentService engine = ctx.getRiskAssessmentService();

        CryptoAsset custom = new CryptoAsset(
                0L, "AST-UNK", "Legacy Custom Token", AssetType.OTHER,
                "Legacy-XOR-Cipher", 128, "Custom legacy scrambling",
                SensitivityLevel.MEDIUM, 5, ExposureLevel.INTERNAL,
                "Legacy", LocalDate.now(), ""
        );
        CryptoAsset saved = ctx.getAssetService().createAsset(custom);

        RiskAssessment persisted = ctx.getRiskAssessmentRepository().findByAssetId(saved.getId()).orElseThrow();
        assertEquals(QuantumThreatCategory.UNASSESSED, persisted.getQuantumThreatCategory());

        List<RiskAssessment> all = engine.assessAllAssets();
        assertFalse(all.isEmpty());

        int postMigration = engine.simulatePostMigrationScore(saved, "ML-KEM-768", 10);
        assertTrue(postMigration < persisted.getTotalScore());
    }
}
