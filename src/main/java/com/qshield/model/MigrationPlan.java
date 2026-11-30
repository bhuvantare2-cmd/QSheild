package com.qshield.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Persisted migration tracking record for an inventory asset in Module 8.
 */
public class MigrationPlan {

    private long id;
    private long assetId;
    private String assetCode;
    private String assetName;
    private String currentAlgorithm;
    private Integer riskScore;
    private RiskLevel riskLevel;

    private MigrationPriority priority;
    private MigrationStatus status;
    private String targetAlgorithm;
    private LocalDate deadline;
    private String implementationNotes;
    private LocalDateTime updatedAt;

    public MigrationPlan() {
        this.priority = MigrationPriority.MEDIUM;
        this.status = MigrationStatus.NOT_STARTED;
        this.updatedAt = LocalDateTime.now();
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

    public String getCurrentAlgorithm() {
        return currentAlgorithm;
    }

    public void setCurrentAlgorithm(String currentAlgorithm) {
        this.currentAlgorithm = currentAlgorithm;
    }

    public Integer getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(Integer riskScore) {
        this.riskScore = riskScore;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public MigrationPriority getPriority() {
        return priority;
    }

    public void setPriority(MigrationPriority priority) {
        this.priority = priority;
    }

    public MigrationStatus getStatus() {
        return status;
    }

    public void setStatus(MigrationStatus status) {
        this.status = status;
    }

    public String getTargetAlgorithm() {
        return targetAlgorithm;
    }

    public void setTargetAlgorithm(String targetAlgorithm) {
        this.targetAlgorithm = targetAlgorithm;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public String getImplementationNotes() {
        return implementationNotes;
    }

    public void setImplementationNotes(String implementationNotes) {
        this.implementationNotes = implementationNotes;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
