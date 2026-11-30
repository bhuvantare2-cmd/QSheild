package com.qshield;

import com.qshield.model.AssetType;
import com.qshield.model.CryptoAsset;
import com.qshield.model.ExposureLevel;
import com.qshield.model.SensitivityLevel;
import com.qshield.service.AssetValidationService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link AssetValidationService}.
 */
class AssetValidationServiceTest {

    private final AssetValidationService validator = new AssetValidationService();

    @Test
    void validAssetPassesValidation() {
        CryptoAsset asset = new CryptoAsset(
                0, "AST-0100", "Edge Gateway", AssetType.TLS,
                "RSA-2048", 2048, "Public TLS endpoint",
                SensitivityLevel.HIGH, 10, ExposureLevel.PUBLIC,
                "SecOps", LocalDate.now(), ""
        );
        assertTrue(validator.validate(asset).isEmpty());
    }

    @Test
    void invalidFieldsProduceClearValidationErrors() {
        CryptoAsset asset = new CryptoAsset();
        asset.setAssetCode("");
        asset.setAssetName(" ");
        asset.setAlgorithm("");
        asset.setKeySize(0);
        asset.setUsage("");
        asset.setDataLifetimeYears(-2);
        asset.setOwnerDepartment("");

        List<String> errors = validator.validate(asset);
        assertFalse(errors.isEmpty());
        assertTrue(errors.size() >= 6);
        assertThrows(IllegalArgumentException.class, () -> validator.validateOrThrow(asset));
    }
}
