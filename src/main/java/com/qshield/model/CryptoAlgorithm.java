package com.qshield.model;

/**
 * Reference entry in QShield's cryptographic algorithm classification catalog.
 */
public class CryptoAlgorithm {

    private String name;
    private AlgorithmFamily family;
    private CryptoPurpose purpose;
    private int defaultKeyOrParamSize;
    private int classicalSecurityBits;
    private String classicalSecuritySummary;
    private QuantumThreatCategory quantumThreatCategory;
    private String recommendedMigrationAction;
    private String standardizationStatus;
    private String technicalExplanation;
    private String referenceSource;

    public CryptoAlgorithm() {
    }

    public CryptoAlgorithm(
            String name,
            AlgorithmFamily family,
            CryptoPurpose purpose,
            int defaultKeyOrParamSize,
            int classicalSecurityBits,
            String classicalSecuritySummary,
            QuantumThreatCategory quantumThreatCategory,
            String recommendedMigrationAction,
            String standardizationStatus,
            String technicalExplanation,
            String referenceSource
    ) {
        this.name = name;
        this.family = family;
        this.purpose = purpose;
        this.defaultKeyOrParamSize = defaultKeyOrParamSize;
        this.classicalSecurityBits = classicalSecurityBits;
        this.classicalSecuritySummary = classicalSecuritySummary;
        this.quantumThreatCategory = quantumThreatCategory;
        this.recommendedMigrationAction = recommendedMigrationAction;
        this.standardizationStatus = standardizationStatus;
        this.technicalExplanation = technicalExplanation;
        this.referenceSource = referenceSource;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AlgorithmFamily getFamily() {
        return family;
    }

    public void setFamily(AlgorithmFamily family) {
        this.family = family;
    }

    public CryptoPurpose getPurpose() {
        return purpose;
    }

    public void setPurpose(CryptoPurpose purpose) {
        this.purpose = purpose;
    }

    public int getDefaultKeyOrParamSize() {
        return defaultKeyOrParamSize;
    }

    public void setDefaultKeyOrParamSize(int defaultKeyOrParamSize) {
        this.defaultKeyOrParamSize = defaultKeyOrParamSize;
    }

    public int getClassicalSecurityBits() {
        return classicalSecurityBits;
    }

    public void setClassicalSecurityBits(int classicalSecurityBits) {
        this.classicalSecurityBits = classicalSecurityBits;
    }

    public String getClassicalSecuritySummary() {
        return classicalSecuritySummary;
    }

    public void setClassicalSecuritySummary(String classicalSecuritySummary) {
        this.classicalSecuritySummary = classicalSecuritySummary;
    }

    public QuantumThreatCategory getQuantumThreatCategory() {
        return quantumThreatCategory;
    }

    public void setQuantumThreatCategory(QuantumThreatCategory quantumThreatCategory) {
        this.quantumThreatCategory = quantumThreatCategory;
    }

    public String getRecommendedMigrationAction() {
        return recommendedMigrationAction;
    }

    public void setRecommendedMigrationAction(String recommendedMigrationAction) {
        this.recommendedMigrationAction = recommendedMigrationAction;
    }

    public String getStandardizationStatus() {
        return standardizationStatus;
    }

    public void setStandardizationStatus(String standardizationStatus) {
        this.standardizationStatus = standardizationStatus;
    }

    public String getTechnicalExplanation() {
        return technicalExplanation;
    }

    public void setTechnicalExplanation(String technicalExplanation) {
        this.technicalExplanation = technicalExplanation;
    }

    public String getReferenceSource() {
        return referenceSource;
    }

    public void setReferenceSource(String referenceSource) {
        this.referenceSource = referenceSource;
    }

    @Override
    public String toString() {
        return name;
    }
}
