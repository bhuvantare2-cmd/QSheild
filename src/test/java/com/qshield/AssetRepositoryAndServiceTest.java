package com.qshield;

import com.qshield.model.AssetType;
import com.qshield.model.CryptoAsset;
import com.qshield.model.ExposureLevel;
import com.qshield.model.SensitivityLevel;
import com.qshield.service.AppContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests SQLite schema initialization, CRUD persistence across restarts,
 * and search/filtering in {@link AppContext} and {@link com.qshield.repository.AssetRepository}.
 */
class AssetRepositoryAndServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void seedsInitialAssetsOnceAndPersistsUserChangesAcrossRestarts() {
        Path dbFile = tempDir.resolve("qshield-test.db");

        // First boot seeds 8 initial assets
        AppContext firstBoot = new AppContext(dbFile);
        List<CryptoAsset> seeded = firstBoot.getAssetService().getAllAssets();
        assertEquals(8, seeded.size(), "Initial launch should seed 8 baseline example assets");

        // Create a custom asset
        CryptoAsset custom = new CryptoAsset(
                0, "AST-9001", "Quantum Research Gateway", AssetType.TLS,
                "X25519", 255, "Research portal TLS key exchange",
                SensitivityLevel.HIGH, 12, ExposureLevel.PUBLIC,
                "Crypto Lab", LocalDate.now(), "Created in test"
        );
        CryptoAsset saved = firstBoot.getAssetService().createAsset(custom);
        assertTrue(saved.getId() > 0);

        // Update the custom asset
        saved.setOwnerDepartment("Applied PQC Lab");
        firstBoot.getAssetService().updateAsset(saved);

        // Delete one of the seeded assets
        CryptoAsset firstSeeded = seeded.get(0);
        assertTrue(firstBoot.getAssetService().deleteAsset(firstSeeded));

        // Second boot on same SQLite file must preserve edits and NOT re-seed deleted assets
        AppContext secondBoot = new AppContext(dbFile);
        List<CryptoAsset> afterRestart = secondBoot.getAssetService().getAllAssets();
        assertEquals(8, afterRestart.size(), "Database must persist changes and not reset on restart");

        CryptoAsset reloadedCustom = secondBoot.getAssetService().getAssetById(saved.getId()).orElseThrow();
        assertEquals("Applied PQC Lab", reloadedCustom.getOwnerDepartment());
        assertFalse(secondBoot.getAssetService().getAssetById(firstSeeded.getId()).isPresent());
    }

    @Test
    void searchAndFilterMatchesTextCategoryAndAlgorithm() {
        Path dbFile = tempDir.resolve("qshield-filter.db");
        AppContext ctx = new AppContext(dbFile);

        List<CryptoAsset> vpnAssets = ctx.getAssetService().searchAndFilter(null, AssetType.VPN, null, null);
        assertEquals(1, vpnAssets.size());
        assertEquals("ECDH P-256", vpnAssets.get(0).getAlgorithm());

        List<CryptoAsset> mlKemAssets = ctx.getAssetService().searchAndFilter("pilot", null, "ML-KEM-768", null);
        assertEquals(1, mlKemAssets.size());
        assertEquals("AST-0007", mlKemAssets.get(0).getAssetCode());
    }
}
