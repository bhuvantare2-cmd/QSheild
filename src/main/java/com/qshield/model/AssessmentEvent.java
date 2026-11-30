package com.qshield.model;

import java.time.LocalDateTime;

/**
 * Audit/activity log record displayed in recent assessment activity feeds.
 */
public class AssessmentEvent {

    private long id;
    private Long assetId;
    private String assetName;
    private String eventType;
    private String summary;
    private Integer scoreSnapshot;
    private LocalDateTime createdAt;

    public AssessmentEvent() {
    }

    public AssessmentEvent(
            long id,
            Long assetId,
            String assetName,
            String eventType,
            String summary,
            Integer scoreSnapshot,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.assetId = assetId;
        this.assetName = assetName;
        this.eventType = eventType;
        this.summary = summary;
        this.scoreSnapshot = scoreSnapshot;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Long getAssetId() {
        return assetId;
    }

    public void setAssetId(Long assetId) {
        this.assetId = assetId;
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Integer getScoreSnapshot() {
        return scoreSnapshot;
    }

    public void setScoreSnapshot(Integer scoreSnapshot) {
        this.scoreSnapshot = scoreSnapshot;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
