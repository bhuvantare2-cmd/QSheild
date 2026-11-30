package com.qshield.report;

import com.qshield.model.CryptoAsset;
import com.qshield.model.MigrationPlan;
import com.qshield.model.MigrationRecommendation;
import com.qshield.model.RiskAssessment;
import com.qshield.service.DashboardAnalyticsService.DashboardSnapshot;
import com.qshield.service.PqcRecommendationService.RoadmapStep;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Immutable snapshot of all sections required for CSV and PDF assessment reports.
 */
public record ReportData(
        String organizationName,
        LocalDateTime generatedAt,
        int quantumHorizonYears,
        DashboardSnapshot summary,
        List<CryptoAsset> assets,
        Map<Long, RiskAssessment> assessmentsByAssetId,
        List<MigrationRecommendation> recommendations,
        Map<Long, MigrationPlan> plansByAssetId,
        List<RoadmapStep> roadmapSteps
) {
}
