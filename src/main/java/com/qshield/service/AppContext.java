package com.qshield.service;

import com.qshield.database.AlgorithmCatalogData;
import com.qshield.database.AssetSeedData;
import com.qshield.database.DatabaseManager;
import com.qshield.model.CryptoAsset;
import com.qshield.report.ReportService;
import com.qshield.repository.AlgorithmRepository;
import com.qshield.repository.AssessmentHistoryRepository;
import com.qshield.repository.AssetRepository;
import com.qshield.repository.MigrationPlanRepository;
import com.qshield.repository.RiskAssessmentRepository;
import com.qshield.repository.SettingsRepository;
import com.qshield.util.AppConfig;

import java.nio.file.Path;

/**
 * Application-wide dependency container that initializes SQLite persistence,
 * seeds baseline reference data once, and wires repositories and services.
 */
public class AppContext {

    private static AppContext instance;

    private final DatabaseManager databaseManager;
    private final AlgorithmRepository algorithmRepository;
    private final AssetRepository assetRepository;
    private final RiskAssessmentRepository riskAssessmentRepository;
    private final MigrationPlanRepository migrationPlanRepository;
    private final AssessmentHistoryRepository historyRepository;
    private final SettingsRepository settingsRepository;

    private final AssetValidationService assetValidationService;
    private final AlgorithmClassificationService algorithmClassificationService;
    private final RiskAssessmentService riskAssessmentService;
    private final PqcRecommendationService pqcRecommendationService;
    private final MigrationPlannerService migrationPlannerService;
    private final DashboardAnalyticsService dashboardAnalyticsService;
    private final ReportService reportService;
    private final AssetService assetService;

    public AppContext(Path databasePath) {
        this.databaseManager = new DatabaseManager(databasePath);
        this.databaseManager.initialize();

        this.algorithmRepository = new AlgorithmRepository(databaseManager);
        this.assetRepository = new AssetRepository(databaseManager);
        this.riskAssessmentRepository = new RiskAssessmentRepository(databaseManager);
        this.migrationPlanRepository = new MigrationPlanRepository(databaseManager);
        this.historyRepository = new AssessmentHistoryRepository(databaseManager);
        this.settingsRepository = new SettingsRepository(databaseManager);

        this.assetValidationService = new AssetValidationService();
        this.algorithmClassificationService = new AlgorithmClassificationService(algorithmRepository);
        this.riskAssessmentService = new RiskAssessmentService(
                riskAssessmentRepository,
                assetRepository,
                algorithmClassificationService,
                settingsRepository,
                historyRepository
        );
        this.pqcRecommendationService = new PqcRecommendationService(
                algorithmClassificationService,
                riskAssessmentService
        );
        this.migrationPlannerService = new MigrationPlannerService(
                migrationPlanRepository,
                assetRepository,
                riskAssessmentService,
                pqcRecommendationService,
                settingsRepository,
                historyRepository
        );

        this.assetService = new AssetService(
                assetRepository,
                historyRepository,
                assetValidationService,
                settingsRepository
        );
        this.assetService.setRiskAssessmentService(riskAssessmentService);

        this.dashboardAnalyticsService = new DashboardAnalyticsService(
                assetService,
                riskAssessmentService,
                migrationPlannerService,
                algorithmClassificationService
        );
        this.reportService = new ReportService(
                assetService,
                riskAssessmentService,
                pqcRecommendationService,
                migrationPlannerService,
                dashboardAnalyticsService,
                settingsRepository,
                historyRepository
        );

        seedInitialDataIfNeeded();
    }

    public static synchronized AppContext getInstance() {
        if (instance == null) {
            instance = new AppContext(AppConfig.getDatabasePath());
        }
        return instance;
    }

    private void seedInitialDataIfNeeded() {
        // Always refresh the authoritative algorithm reference catalog non-destructively.
        algorithmRepository.upsertAll(AlgorithmCatalogData.buildBaselineCatalog());

        // Seed example assets only once so user deletions/edits persist across launches.
        String seededFlag = settingsRepository.getValue(SettingsRepository.KEY_INITIAL_SEED_DONE).orElse("false");
        if (!"true".equalsIgnoreCase(seededFlag) && assetRepository.countAll() == 0) {
            for (CryptoAsset asset : AssetSeedData.buildInitialAssets()) {
                assetService.createAsset(asset);
            }
            migrationPlannerService.syncMissingPlansFromInventory();
            settingsRepository.setValue(SettingsRepository.KEY_INITIAL_SEED_DONE, "true");
        } else {
            // Ensure any existing unassessed assets (e.g. upgraded from earlier phase DB) get assessed
            for (CryptoAsset asset : assetRepository.findAll()) {
                if (asset.getLatestRiskScore() == null) {
                    riskAssessmentService.assessAndPersist(asset, false);
                }
            }
        }
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public AlgorithmRepository getAlgorithmRepository() {
        return algorithmRepository;
    }

    public AssetRepository getAssetRepository() {
        return assetRepository;
    }

    public RiskAssessmentRepository getRiskAssessmentRepository() {
        return riskAssessmentRepository;
    }

    public MigrationPlanRepository getMigrationPlanRepository() {
        return migrationPlanRepository;
    }

    public AssessmentHistoryRepository getHistoryRepository() {
        return historyRepository;
    }

    public SettingsRepository getSettingsRepository() {
        return settingsRepository;
    }

    public AssetValidationService getAssetValidationService() {
        return assetValidationService;
    }

    public AlgorithmClassificationService getAlgorithmClassificationService() {
        return algorithmClassificationService;
    }

    public RiskAssessmentService getRiskAssessmentService() {
        return riskAssessmentService;
    }

    public PqcRecommendationService getPqcRecommendationService() {
        return pqcRecommendationService;
    }

    public MigrationPlannerService getMigrationPlannerService() {
        return migrationPlannerService;
    }

    public DashboardAnalyticsService getDashboardAnalyticsService() {
        return dashboardAnalyticsService;
    }

    public ReportService getReportService() {
        return reportService;
    }

    public AssetService getAssetService() {
        return assetService;
    }
}
