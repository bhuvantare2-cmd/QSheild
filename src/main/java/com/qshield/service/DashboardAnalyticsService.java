package com.qshield.service;

import com.qshield.model.CryptoAsset;
import com.qshield.model.MigrationPlan;
import com.qshield.model.MigrationPriority;
import com.qshield.model.QuantumThreatCategory;
import com.qshield.model.RiskAssessment;
import com.qshield.model.RiskLevel;
import com.qshield.service.MigrationPlannerService.MigrationProgressSummary;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Computes real-time dashboard KPIs and chart series from persisted SQLite data.
 */
public class DashboardAnalyticsService {

    public record BeforeAfterScore(String assetCode, String assetName, int currentScore, int projectedScore) {
    }

    public record DashboardSnapshot(
            int totalAssets,
            int quantumVulnerableAssets,
            int urgentMigrationAssets,
            int pqcSafeAssets,
            double averageRiskScore,
            double migrationProgressRatio,
            Map<RiskLevel, Integer> riskDistribution,
            Map<String, Integer> algorithmDistribution,
            Map<QuantumThreatCategory, Integer> threatDistribution,
            Map<MigrationPriority, Integer> priorityDistribution,
            List<BeforeAfterScore> beforeAfterComparison
    ) {
    }

    private final AssetService assetService;
    private final RiskAssessmentService riskAssessmentService;
    private final MigrationPlannerService migrationPlannerService;
    private final AlgorithmClassificationService classificationService;

    public DashboardAnalyticsService(
            AssetService assetService,
            RiskAssessmentService riskAssessmentService,
            MigrationPlannerService migrationPlannerService,
            AlgorithmClassificationService classificationService
    ) {
        this.assetService = assetService;
        this.riskAssessmentService = riskAssessmentService;
        this.migrationPlannerService = migrationPlannerService;
        this.classificationService = classificationService;
    }

    public DashboardSnapshot buildSnapshot(int horizonYears) {
        List<CryptoAsset> assets = assetService.getAllAssets();
        List<RiskAssessment> assessments = riskAssessmentService.getAllAssessments();
        if (assessments.size() < assets.size()) {
            assessments = riskAssessmentService.assessAllAssets();
        }
        migrationPlannerService.syncMissingPlansFromInventory();
        List<MigrationPlan> plans = migrationPlannerService.getAllPlans();
        MigrationProgressSummary progress = migrationPlannerService.calculateProgress();

        Map<Long, RiskAssessment> assessmentByAsset = new LinkedHashMap<>();
        for (RiskAssessment r : assessments) {
            assessmentByAsset.put(r.getAssetId(), r);
        }

        Map<Long, MigrationPlan> planByAsset = new LinkedHashMap<>();
        for (MigrationPlan p : plans) {
            planByAsset.put(p.getAssetId(), p);
        }

        Map<RiskLevel, Integer> riskDist = new EnumMap<>(RiskLevel.class);
        for (RiskLevel level : RiskLevel.values()) {
            riskDist.put(level, 0);
        }

        Map<QuantumThreatCategory, Integer> threatDist = new EnumMap<>(QuantumThreatCategory.class);
        for (QuantumThreatCategory cat : QuantumThreatCategory.values()) {
            threatDist.put(cat, 0);
        }

        Map<MigrationPriority, Integer> priorityDist = new EnumMap<>(MigrationPriority.class);
        for (MigrationPriority prio : MigrationPriority.values()) {
            priorityDist.put(prio, 0);
        }

        Map<String, Integer> algDist = new LinkedHashMap<>();

        int quantumVulnerable = 0;
        int urgentMigration = 0;
        int pqcSafe = 0;
        double scoreSum = 0.0;
        List<BeforeAfterScore> comparison = new ArrayList<>();

        for (CryptoAsset asset : assets) {
            algDist.merge(asset.getAlgorithm(), 1, Integer::sum);

            RiskAssessment r = assessmentByAsset.get(asset.getId());
            if (r == null) {
                r = riskAssessmentService.evaluate(asset, horizonYears);
            }
            scoreSum += r.getTotalScore();
            riskDist.merge(r.getRiskLevel(), 1, Integer::sum);

            QuantumThreatCategory threat = r.getQuantumThreatCategory();
            threatDist.merge(threat, 1, Integer::sum);

            if (threat == QuantumThreatCategory.SHOR_VULNERABLE || threat == QuantumThreatCategory.UNASSESSED) {
                quantumVulnerable++;
            } else if (threat == QuantumThreatCategory.NIST_PQC_STANDARDIZED) {
                pqcSafe++;
            }

            if (r.getRiskLevel() == RiskLevel.CRITICAL || r.getRiskLevel() == RiskLevel.HIGH) {
                urgentMigration++;
            }

            MigrationPlan plan = planByAsset.get(asset.getId());
            String targetAlg = plan != null && plan.getTargetAlgorithm() != null && !plan.getTargetAlgorithm().isBlank()
                    ? plan.getTargetAlgorithm()
                    : inferDefaultPqcTarget(asset);
            int projected = riskAssessmentService.simulatePostMigrationScore(asset, targetAlg, horizonYears);
            comparison.add(new BeforeAfterScore(asset.getAssetCode(), asset.getAssetName(), r.getTotalScore(), projected));
        }

        for (MigrationPlan plan : plans) {
            priorityDist.merge(plan.getPriority(), 1, Integer::sum);
        }

        double avgScore = assets.isEmpty() ? 0.0 : scoreSum / assets.size();
        return new DashboardSnapshot(
                assets.size(),
                quantumVulnerable,
                urgentMigration,
                pqcSafe,
                avgScore,
                progress.progressRatio(),
                riskDist,
                algDist,
                threatDist,
                priorityDist,
                comparison
        );
    }

    private String inferDefaultPqcTarget(CryptoAsset asset) {
        var alg = classificationService.classify(asset.getAlgorithm(), asset.getKeySize());
        return switch (alg.getPurpose()) {
            case DIGITAL_SIGNATURE -> "ML-DSA-65";
            case KEY_ESTABLISHMENT, PUBLIC_KEY_ENCRYPTION -> "ML-KEM-768";
            case SYMMETRIC_ENCRYPTION -> "AES-256";
            case HASHING -> "SHA-384";
            case OTHER -> "ML-KEM-768";
        };
    }
}
