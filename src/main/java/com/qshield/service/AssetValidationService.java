package com.qshield.service;

import com.qshield.model.CryptoAsset;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates {@link CryptoAsset} fields before persistence or risk assessment.
 */
public class AssetValidationService {

    /**
     * Validates an asset and returns a list of human-readable validation error messages.
     * An empty list indicates the asset is valid.
     */
    public List<String> validate(CryptoAsset asset) {
        List<String> errors = new ArrayList<>();
        if (asset == null) {
            errors.add("Asset object must not be null.");
            return errors;
        }
        if (asset.getAssetCode() == null || asset.getAssetCode().isBlank()) {
            errors.add("Asset ID / Code is required.");
        } else if (asset.getAssetCode().trim().length() > 32) {
            errors.add("Asset ID / Code must be 32 characters or fewer.");
        }
        if (asset.getAssetName() == null || asset.getAssetName().isBlank()) {
            errors.add("Asset name is required.");
        } else if (asset.getAssetName().trim().length() > 120) {
            errors.add("Asset name must be 120 characters or fewer.");
        }
        if (asset.getAssetType() == null) {
            errors.add("Asset type is required.");
        }
        if (asset.getAlgorithm() == null || asset.getAlgorithm().isBlank()) {
            errors.add("Cryptographic algorithm is required.");
        }
        if (asset.getKeySize() <= 0 || asset.getKeySize() > 65536) {
            errors.add("Key or parameter size must be between 1 and 65536.");
        }
        if (asset.getUsage() == null || asset.getUsage().isBlank()) {
            errors.add("Cryptographic usage description is required.");
        }
        if (asset.getDataSensitivity() == null) {
            errors.add("Data sensitivity level is required.");
        }
        if (asset.getDataLifetimeYears() < 0 || asset.getDataLifetimeYears() > 100) {
            errors.add("Data lifetime must be between 0 and 100 years.");
        }
        if (asset.getExposureLevel() == null) {
            errors.add("Exposure level is required.");
        }
        if (asset.getOwnerDepartment() == null || asset.getOwnerDepartment().isBlank()) {
            errors.add("Owner or department is required.");
        }
        if (asset.getDateAdded() == null) {
            errors.add("Date added is required.");
        }
        return errors;
    }

    /**
     * Validates an asset and throws {@link IllegalArgumentException} if invalid.
     */
    public void validateOrThrow(CryptoAsset asset) {
        List<String> errors = validate(asset);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errors));
        }
    }
}
