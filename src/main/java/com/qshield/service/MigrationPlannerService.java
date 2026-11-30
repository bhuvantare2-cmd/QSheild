package com.qshield.service;

import com.qshield.model.AppSettings;
import com.qshield.model.CryptoAsset;
import com.qshield.model.MigrationPlan;
import com.qshield.model.MigrationPriority;
import com.qshield.model.MigrationRecommendation;
import com.qshield.model.MigrationStatus;
import com.qshield.model.QuantumThreatCategory;
import com.qshield.model.RiskAssessment;
import com.qshield.repository.AssessmentHistoryRepository;
import com.qshield.repository.AssetRepository;
import com.qshield.repository.MigrationPlanRepository;
import com.qshield.repository.SettingsRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Module 8: Migration Planner Service.
 *
 * <p>Synchronizes inventory assets with prioritized migration plans, tracks
 * status transitions, and computes overall migration progress metrics.</p>
 */
public class MigrationPlannerService {

    /**
     * Aggregated progress metrics computed from live {@code migration_plans} records.
     */
    public record MigrationProgressSummary(
            int totalPlans,
            int completedCount,
            int testingCount,
            int inProgressCount,
            int plannedCount,
            int notStartedCount,
            double progressRatio
    ) {
    }

    private final MigrationPlanRepository planRepository;
    private final AssetRepository assetRepository;
    private final RiskAssessmentService riskAssessmentService;
    private final PqcRecommendationService recommendationService;
    private final SettingsRepository settingsRepository;
    private final AssessmentHistoryRepository historyRepository;

    public MigrationPlannerService(
            MigrationPlanRepository planRepository,
            AssetRepository assetRepository,
            RiskAssessmentService riskAssessmentService,
            PqcRecommendationService recommendationService,
            SettingsRepository settingsRepository,
            AssessmentHistoryRepository historyRepository
    ) {
        this.planRepository = planRepository;
        this.assetRepository = assetRepository;
        this.riskAssessmentService = riskAssessmentService;
        this.recommendationService = recommendationService;
        this.settingsRepository = settingsRepository;
        this.historyRepository = historyRepository;
    }

    public List<MigrationPlan> getAllPlans() {
        return planRepository.findAll();
    }

    public Optional<MigrationPlan> getPlanForAsset(long assetId) {
        return planRepository.findByAssetId(assetId);
    }

    /**
     * Creates default migration plans for any inventory assets that do not yet have one,
     * pre-populating suggested priority, target PQC algorithm, and baseline status.
     *
     * @return number of newly created plans
     */
    public int syncMissingPlansFromInventory() {
        List<CryptoAsset> assets = assetRepository.findAll();
        AppSettings settings = settingsRepository.loadSettings();
        int created = 0;

        for (CryptoAsset asset : assets) {
            if (planRepository.findByAssetId(asset.getId()).isPresent()) {
                continue;
            }
            RiskAssessment assessment = riskAssessmentService.evaluate(asset, settings.getQuantumHorizonYears());
            MigrationRecommendation rec = recommendationService.recommendForAsset(asset, assessment);

            MigrationPlan plan = new MigrationPlan();
            plan.setAssetId(asset.getId());
            plan.setPriority(rec.getSuggestedPriority());
            plan.setTargetAlgorithm(rec.getRecommendedTarget());

            if (assessment.getQuantumThreatCategory() == QuantumThreatCategory.NIST_PQC_STANDARDIZED) {
                plan.setStatus(MigrationStatus.TESTING);
                plan.setDeadline(LocalDate.now().plusMonths(3));
                plan.setImplementationNotes("PQC algorithm already deployed; monitor interoperability and FIPS updates.");
            } else {
                plan.setStatus(MigrationStatus.NOT_STARTED);
                plan.setDeadline(defaultDeadlineForPriority(rec.getSuggestedPriority()));
                plan.setImplementationNotes(rec.getRationale());
            }

            planRepository.upsert(plan);
            created++;
        }

        if (created > 0) {
            historyRepository.recordEvent(
                    null,
                    "Migration Planner",
                    "PLANS_SYNCED",
                    "Generated " + created + " migration plan(s) from risk assessment recommendations",
                    null
            );
        }
        return created;
    }

    public void savePlan(MigrationPlan plan, String assetName) {
        if (plan.getTargetAlgorithm() == null || plan.getTargetAlgorithm().isBlank()) {
            throw new IllegalArgumentException("Target algorithm or action cannot be blank.");
        }
        planRepository.upsert(plan);
        historyRepository.recordEvent(
                plan.getAssetId(),
                assetName != null ? assetName : "Asset #" + plan.getAssetId(),
                "PLAN_UPDATED",
                "Migration status set to " + plan.getStatus().getDisplayName()
                        + " (Priority: " + plan.getPriority().getDisplayName() + ")",
                plan.getRiskScore()
        );
    }

    public MigrationProgressSummary calculateProgress() {
        List<MigrationPlan> plans = planRepository.findAll();
        int total = plans.size();
        int completed = 0;
        int testing = 0;
        int inProgress = 0;
        int planned = 0;
        int notStarted = 0;
        double weightedSum = 0.0;

        for (MigrationPlan plan : plans) {
            switch (plan.getStatus()) {
                case COMPLETED -> {
                    completed++;
                    weightedSum += 1.0;
                }
                case TESTING -> {
                    testing++;
                    weightedSum += 0.75;
                }
                case IN_PROGRESS -> {
                    inProgress++;
                    weightedSum += 0.50;
                }
                case PLANNED -> {
                    planned++;
                    weightedSum += 0.25;
                }
                case NOT_STARTED -> notStarted++;
            }
        }

        double ratio = total == 0 ? 0.0 : weightedSum / total;
        return new MigrationProgressSummary(total, completed, testing, inProgress, planned, notStarted, ratio);
    }

    private static LocalDate defaultDeadlineForPriority(MigrationPriority priority) {
        LocalDate today = LocalDate.now();
        return switch (priority) {
            case CRITICAL -> today.plusMonths(6);
            case HIGH -> today.plusMonths(12);
            case MEDIUM -> today.plusMonths(18);
            case LOW -> today.plusMonths(24);
        };
    }
}
