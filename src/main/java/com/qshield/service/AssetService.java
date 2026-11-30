package com.qshield.service;

import com.qshield.model.AssetType;
import com.qshield.model.CryptoAsset;
import com.qshield.model.RiskLevel;
import com.qshield.repository.AssetRepository;
import com.qshield.repository.AssessmentHistoryRepository;
import com.qshield.repository.SettingsRepository;

import java.util.List;
import java.util.Optional;

/**
 * Coordinates validated CRUD operations, automatic risk reassessment,
 * and activity logging for cryptographic assets.
 */
public class AssetService {

    private final AssetRepository assetRepository;
    private final AssessmentHistoryRepository historyRepository;
    private final AssetValidationService validationService;
    private final SettingsRepository settingsRepository;
    private RiskAssessmentService riskAssessmentService;

    public AssetService(
            AssetRepository assetRepository,
            AssessmentHistoryRepository historyRepository,
            AssetValidationService validationService,
            SettingsRepository settingsRepository
    ) {
        this.assetRepository = assetRepository;
        this.historyRepository = historyRepository;
        this.validationService = validationService;
        this.settingsRepository = settingsRepository;
    }

    public void setRiskAssessmentService(RiskAssessmentService riskAssessmentService) {
        this.riskAssessmentService = riskAssessmentService;
    }

    public List<CryptoAsset> getAllAssets() {
        return assetRepository.findAll();
    }

    public Optional<CryptoAsset> getAssetById(long id) {
        return assetRepository.findById(id);
    }

    public List<CryptoAsset> searchAndFilter(
            String searchText,
            AssetType categoryFilter,
            String algorithmFilter,
            RiskLevel riskFilter
    ) {
        return assetRepository.searchAndFilter(searchText, categoryFilter, algorithmFilter, riskFilter);
    }

    public String generateNextAssetCode() {
        return assetRepository.generateNextAssetCode();
    }

    public CryptoAsset createAsset(CryptoAsset asset) {
        if (asset.getAssetCode() == null || asset.getAssetCode().isBlank()) {
            asset.setAssetCode(assetRepository.generateNextAssetCode());
        }
        validationService.validateOrThrow(asset);
        CryptoAsset saved = assetRepository.insert(asset);

        if (riskAssessmentService != null && settingsRepository.loadSettings().isAutoAssessOnSave()) {
            var assessment = riskAssessmentService.assessAndPersist(saved, false);
            saved.setLatestRiskScore(assessment.getTotalScore());
            saved.setLatestRiskLevel(assessment.getRiskLevel());
        }

        historyRepository.recordEvent(
                saved.getId(),
                saved.getAssetName(),
                "ASSET_CREATED",
                "Registered " + saved.getAlgorithm() + " (" + saved.getAssetType().getDisplayName() + ")",
                saved.getLatestRiskScore()
        );
        return saved;
    }

    public void updateAsset(CryptoAsset asset) {
        validationService.validateOrThrow(asset);
        assetRepository.update(asset);

        if (riskAssessmentService != null && settingsRepository.loadSettings().isAutoAssessOnSave()) {
            var assessment = riskAssessmentService.assessAndPersist(asset, false);
            asset.setLatestRiskScore(assessment.getTotalScore());
            asset.setLatestRiskLevel(assessment.getRiskLevel());
        }

        historyRepository.recordEvent(
                asset.getId(),
                asset.getAssetName(),
                "ASSET_UPDATED",
                "Updated metadata for " + asset.getAlgorithm() + " (" + asset.getAssetCode() + ")",
                asset.getLatestRiskScore()
        );
    }

    public boolean deleteAsset(CryptoAsset asset) {
        if (asset == null) {
            return false;
        }
        boolean deleted = assetRepository.deleteById(asset.getId());
        if (deleted) {
            historyRepository.recordEvent(
                    null,
                    asset.getAssetName(),
                    "ASSET_DELETED",
                    "Removed asset " + asset.getAssetCode() + " (" + asset.getAlgorithm() + ")",
                    null
            );
        }
        return deleted;
    }
}
