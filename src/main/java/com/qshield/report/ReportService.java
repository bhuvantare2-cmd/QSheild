package com.qshield.report;

import com.qshield.model.AppSettings;
import com.qshield.model.CryptoAsset;
import com.qshield.model.MigrationPlan;
import com.qshield.model.MigrationRecommendation;
import com.qshield.model.RiskAssessment;
import com.qshield.repository.AssessmentHistoryRepository;
import com.qshield.repository.SettingsRepository;
import com.qshield.service.AssetService;
import com.qshield.service.DashboardAnalyticsService;
import com.qshield.service.MigrationPlannerService;
import com.qshield.service.PqcRecommendationService;
import com.qshield.service.RiskAssessmentService;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Coordinates assembling live assessment data and exporting CSV or PDF reports.
 */
public class ReportService {

    private final AssetService assetService;
    private final RiskAssessmentService riskAssessmentService;
    private final PqcRecommendationService recommendationService;
    private final MigrationPlannerService migrationPlannerService;
    private final DashboardAnalyticsService analyticsService;
    private final SettingsRepository settingsRepository;
    private final AssessmentHistoryRepository historyRepository;
    private final CsvReportGenerator csvGenerator;
    private final PdfReportGenerator pdfGenerator;

    public ReportService(
            AssetService assetService,
            RiskAssessmentService riskAssessmentService,
            PqcRecommendationService recommendationService,
            MigrationPlannerService migrationPlannerService,
            DashboardAnalyticsService analyticsService,
            SettingsRepository settingsRepository,
            AssessmentHistoryRepository historyRepository
    ) {
        this.assetService = assetService;
        this.riskAssessmentService = riskAssessmentService;
        this.recommendationService = recommendationService;
        this.migrationPlannerService = migrationPlannerService;
        this.analyticsService = analyticsService;
        this.settingsRepository = settingsRepository;
        this.historyRepository = historyRepository;
        this.csvGenerator = new CsvReportGenerator();
        this.pdfGenerator = new PdfReportGenerator();
    }

    public ReportData buildReportData() {
        AppSettings settings = settingsRepository.loadSettings();
        int horizon = settings.getQuantumHorizonYears();

        List<CryptoAsset> assets = assetService.getAllAssets();
        List<RiskAssessment> assessments = riskAssessmentService.assessAllAssets();
        migrationPlannerService.syncMissingPlansFromInventory();
        List<MigrationPlan> plans = migrationPlannerService.getAllPlans();

        Map<Long, RiskAssessment> assessmentMap = new LinkedHashMap<>();
        for (RiskAssessment r : assessments) {
            assessmentMap.put(r.getAssetId(), r);
        }
        Map<Long, MigrationPlan> planMap = new LinkedHashMap<>();
        for (MigrationPlan p : plans) {
            planMap.put(p.getAssetId(), p);
        }

        List<MigrationRecommendation> recs = recommendationService.generateRecommendations(assets, horizon);
        var snapshot = analyticsService.buildSnapshot(horizon);
        var roadmap = recommendationService.getActionableRoadmap();

        return new ReportData(
                settings.getOrganizationName(),
                LocalDateTime.now(),
                horizon,
                snapshot,
                assets,
                assessmentMap,
                recs,
                planMap,
                roadmap
        );
    }

    public void exportCsv(Path outputPath) throws IOException {
        ReportData data = buildReportData();
        csvGenerator.export(data, outputPath);
        historyRepository.recordEvent(
                null,
                "Assessment Report",
                "CSV_EXPORTED",
                "Exported CSV report to " + outputPath.getFileName(),
                null
        );
    }

    public void exportPdf(Path outputPath) throws IOException {
        ReportData data = buildReportData();
        pdfGenerator.export(data, outputPath);
        historyRepository.recordEvent(
                null,
                "Assessment Report",
                "PDF_EXPORTED",
                "Exported PDF report to " + outputPath.getFileName(),
                null
        );
    }
}
