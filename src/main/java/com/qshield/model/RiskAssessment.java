package com.qshield.model;

import java.time.LocalDateTime;

/**
 * Persisted, explainable quantum risk assessment result for a {@link CryptoAsset}.
 *
 * <p>Scores range from 0 to 100 and model relative migration prioritization rather
 * than real-world attack probabilities or quantum hardware timelines.</p>
 */
public class RiskAssessment {

    private long id;
    private long assetId;
    private String assetCode;
    private String assetName;
    private String algorithm;
    private AlgorithmFamily algorithmFamily;
    private QuantumThreatCategory quantumThreatCategory;

    private int algorithmBaseScore;
    private int keySizeAdjustment;
    private int sensitivityScore;
    private int lifetimeScore;
    private int exposureScore;
    private int hndlBonusScore;
    private int totalScore;

    private RiskLevel riskLevel;
    private String migrationUrgency;
    private String explanation;
    private LocalDateTime assessedAt;

    public RiskAssessment() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getAssetId() {
        return assetId;
    }

    public void setAssetId(long assetId) {
        this.assetId = assetId;
    }

    public String getAssetCode() {
        return assetCode;
    }

    public void setAssetCode(String assetCode) {
        this.assetCode = assetCode;
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    public AlgorithmFamily getAlgorithmFamily() {
        return algorithmFamily;
    }

    public void setAlgorithmFamily(AlgorithmFamily algorithmFamily) {
        this.algorithmFamily = algorithmFamily;
    }

    public QuantumThreatCategory getQuantumThreatCategory() {
        return quantumThreatCategory;
    }

    public void setQuantumThreatCategory(QuantumThreatCategory quantumThreatCategory) {
        this.quantumThreatCategory = quantumThreatCategory;
    }

    public int getAlgorithmBaseScore() {
        return algorithmBaseScore;
    }

    public void setAlgorithmBaseScore(int algorithmBaseScore) {
        this.algorithmBaseScore = algorithmBaseScore;
    }

    public int getKeySizeAdjustment() {
        return keySizeAdjustment;
    }

    public void setKeySizeAdjustment(int keySizeAdjustment) {
        this.keySizeAdjustment = keySizeAdjustment;
    }

    public int getSensitivityScore() {
        return sensitivityScore;
    }

    public void setSensitivityScore(int sensitivityScore) {
        this.sensitivityScore = sensitivityScore;
    }

    public int getLifetimeScore() {
        return lifetimeScore;
    }

    public void setLifetimeScore(int lifetimeScore) {
        this.lifetimeScore = lifetimeScore;
    }

    public int getExposureScore() {
        return exposureScore;
    }

    public void setExposureScore(int exposureScore) {
        this.exposureScore = exposureScore;
    }

    public int getHndlBonusScore() {
        return hndlBonusScore;
    }

    public void setHndlBonusScore(int hndlBonusScore) {
        this.hndlBonusScore = hndlBonusScore;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getMigrationUrgency() {
        return migrationUrgency;
    }

    public void setMigrationUrgency(String migrationUrgency) {
        this.migrationUrgency = migrationUrgency;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public LocalDateTime getAssessedAt() {
        return assessedAt;
    }

    public void setAssessedAt(LocalDateTime assessedAt) {
        this.assessedAt = assessedAt;
    }
}
