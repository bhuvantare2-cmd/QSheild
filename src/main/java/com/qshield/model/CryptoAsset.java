package com.qshield.model;

import java.time.LocalDate;

/**
 * Domain model representing a cryptographic asset registered in the QShield inventory.
 */
public class CryptoAsset {

    private long id;
    private String assetCode;
    private String assetName;
    private AssetType assetType;
    private String algorithm;
    private int keySize;
    private String usage;
    private SensitivityLevel dataSensitivity;
    private int dataLifetimeYears;
    private ExposureLevel exposureLevel;
    private String ownerDepartment;
    private LocalDate dateAdded;
    private String notes;

    // Transient / joined summary fields populated from risk assessment & migration status
    private Integer latestRiskScore;
    private RiskLevel latestRiskLevel;
    private MigrationStatus migrationStatus;

    public CryptoAsset() {
        this.assetType = AssetType.OTHER;
        this.dataSensitivity = SensitivityLevel.MEDIUM;
        this.exposureLevel = ExposureLevel.INTERNAL;
        this.dateAdded = LocalDate.now();
        this.migrationStatus = MigrationStatus.NOT_STARTED;
    }

    public CryptoAsset(
            long id,
            String assetCode,
            String assetName,
            AssetType assetType,
            String algorithm,
            int keySize,
            String usage,
            SensitivityLevel dataSensitivity,
            int dataLifetimeYears,
            ExposureLevel exposureLevel,
            String ownerDepartment,
            LocalDate dateAdded,
            String notes
    ) {
        this.id = id;
        this.assetCode = assetCode;
        this.assetName = assetName;
        this.assetType = assetType;
        this.algorithm = algorithm;
        this.keySize = keySize;
        this.usage = usage;
        this.dataSensitivity = dataSensitivity;
        this.dataLifetimeYears = dataLifetimeYears;
        this.exposureLevel = exposureLevel;
        this.ownerDepartment = ownerDepartment;
        this.dateAdded = dateAdded;
        this.notes = notes;
        this.migrationStatus = MigrationStatus.NOT_STARTED;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public AssetType getAssetType() {
        return assetType;
    }

    public void setAssetType(AssetType assetType) {
        this.assetType = assetType;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    public int getKeySize() {
        return keySize;
    }

    public void setKeySize(int keySize) {
        this.keySize = keySize;
    }

    public String getUsage() {
        return usage;
    }

    public void setUsage(String usage) {
        this.usage = usage;
    }

    public SensitivityLevel getDataSensitivity() {
        return dataSensitivity;
    }

    public void setDataSensitivity(SensitivityLevel dataSensitivity) {
        this.dataSensitivity = dataSensitivity;
    }

    public int getDataLifetimeYears() {
        return dataLifetimeYears;
    }

    public void setDataLifetimeYears(int dataLifetimeYears) {
        this.dataLifetimeYears = dataLifetimeYears;
    }

    public ExposureLevel getExposureLevel() {
        return exposureLevel;
    }

    public void setExposureLevel(ExposureLevel exposureLevel) {
        this.exposureLevel = exposureLevel;
    }

    public String getOwnerDepartment() {
        return ownerDepartment;
    }

    public void setOwnerDepartment(String ownerDepartment) {
        this.ownerDepartment = ownerDepartment;
    }

    public LocalDate getDateAdded() {
        return dateAdded;
    }

    public void setDateAdded(LocalDate dateAdded) {
        this.dateAdded = dateAdded;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Integer getLatestRiskScore() {
        return latestRiskScore;
    }

    public void setLatestRiskScore(Integer latestRiskScore) {
        this.latestRiskScore = latestRiskScore;
    }

    public RiskLevel getLatestRiskLevel() {
        return latestRiskLevel;
    }

    public void setLatestRiskLevel(RiskLevel latestRiskLevel) {
        this.latestRiskLevel = latestRiskLevel;
    }

    public MigrationStatus getMigrationStatus() {
        return migrationStatus;
    }

    public void setMigrationStatus(MigrationStatus migrationStatus) {
        this.migrationStatus = migrationStatus;
    }

    @Override
    public String toString() {
        return assetCode != null && !assetCode.isBlank()
                ? assetCode + " - " + assetName
                : assetName;
    }
}
