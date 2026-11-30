package com.qshield.model;

/**
 * Generated PQC migration recommendation for a specific cryptographic asset,
 * detailing target candidates, trade-offs, complexity, and priority rank.
 */
public class MigrationRecommendation {

    private long assetId;
    private String assetCode;
    private String assetName;
    private String currentAlgorithm;
    private CryptoPurpose cryptographicPurpose;
    private QuantumThreatCategory quantumThreatCategory;
    private RiskLevel riskLevel;
    private int riskScore;

    private String recommendedTarget;
    private MigrationPriority suggestedPriority;
    private String migrationComplexity;
    private String rationale;
    private String purposeAndInterchangeabilityNote;
    private String sizeAndPerformanceImpact;
    private String compatibilityConsiderations;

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

    public String getCurrentAlgorithm() {
        return currentAlgorithm;
    }

    public void setCurrentAlgorithm(String currentAlgorithm) {
        this.currentAlgorithm = currentAlgorithm;
    }

    public CryptoPurpose getCryptographicPurpose() {
        return cryptographicPurpose;
    }

    public void setCryptographicPurpose(CryptoPurpose cryptographicPurpose) {
        this.cryptographicPurpose = cryptographicPurpose;
    }

    public QuantumThreatCategory getQuantumThreatCategory() {
        return quantumThreatCategory;
    }

    public void setQuantumThreatCategory(QuantumThreatCategory quantumThreatCategory) {
        this.quantumThreatCategory = quantumThreatCategory;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
    }

    public String getRecommendedTarget() {
        return recommendedTarget;
    }

    public void setRecommendedTarget(String recommendedTarget) {
        this.recommendedTarget = recommendedTarget;
    }

    public MigrationPriority getSuggestedPriority() {
        return suggestedPriority;
    }

    public void setSuggestedPriority(MigrationPriority suggestedPriority) {
        this.suggestedPriority = suggestedPriority;
    }

    public String getMigrationComplexity() {
        return migrationComplexity;
    }

    public void setMigrationComplexity(String migrationComplexity) {
        this.migrationComplexity = migrationComplexity;
    }

    public String getRationale() {
        return rationale;
    }

    public void setRationale(String rationale) {
        this.rationale = rationale;
    }

    public String getPurposeAndInterchangeabilityNote() {
        return purposeAndInterchangeabilityNote;
    }

    public void setPurposeAndInterchangeabilityNote(String purposeAndInterchangeabilityNote) {
        this.purposeAndInterchangeabilityNote = purposeAndInterchangeabilityNote;
    }

    public String getSizeAndPerformanceImpact() {
        return sizeAndPerformanceImpact;
    }

    public void setSizeAndPerformanceImpact(String sizeAndPerformanceImpact) {
        this.sizeAndPerformanceImpact = sizeAndPerformanceImpact;
    }

    public String getCompatibilityConsiderations() {
        return compatibilityConsiderations;
    }

    public void setCompatibilityConsiderations(String compatibilityConsiderations) {
        this.compatibilityConsiderations = compatibilityConsiderations;
    }
}
