package com.qshield.controller;

import com.qshield.model.AssessmentEvent;
import com.qshield.model.MigrationPriority;
import com.qshield.model.QuantumThreatCategory;
import com.qshield.model.RiskLevel;
import com.qshield.service.AppContext;
import com.qshield.service.DashboardAnalyticsService.BeforeAfterScore;
import com.qshield.service.DashboardAnalyticsService.DashboardSnapshot;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Controller for Modules 1 & 6: Live Cybersecurity Dashboard and Risk Visualizations.
 * All KPIs and JavaFX charts pull live aggregated records from SQLite.
 */
public class DashboardController implements RefreshableView {

    private static final DateTimeFormatter EVENT_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private Label totalAssetsLabel;
    @FXML private Label quantumVulnerableLabel;
    @FXML private Label urgentMigrationLabel;
    @FXML private Label pqcSafeLabel;
    @FXML private Label overallRiskScoreLabel;
    @FXML private Label migrationProgressLabel;

    @FXML private PieChart riskDistributionChart;
    @FXML private BarChart<String, Number> algorithmDistributionChart;
    @FXML private PieChart threatDistributionChart;
    @FXML private BarChart<String, Number> priorityDistributionChart;
    @FXML private BarChart<String, Number> beforeAfterChart;
    @FXML private ListView<String> recentActivityList;

    @FXML
    public void initialize() {
        onViewActivated();
    }

    @Override
    public void onViewActivated() {
        AppContext ctx = AppContext.getInstance();
        int horizon = ctx.getSettingsRepository().loadSettings().getQuantumHorizonYears();
        DashboardSnapshot snapshot = ctx.getDashboardAnalyticsService().buildSnapshot(horizon);

        totalAssetsLabel.setText(String.valueOf(snapshot.totalAssets()));
        quantumVulnerableLabel.setText(String.valueOf(snapshot.quantumVulnerableAssets()));
        urgentMigrationLabel.setText(String.valueOf(snapshot.urgentMigrationAssets()));
        pqcSafeLabel.setText(String.valueOf(snapshot.pqcSafeAssets()));
        overallRiskScoreLabel.setText(String.format("%.1f", snapshot.averageRiskScore()));
        migrationProgressLabel.setText(String.format("%.0f%%", snapshot.migrationProgressRatio() * 100.0));

        populateRiskPieChart(snapshot.riskDistribution());
        populateAlgorithmBarChart(snapshot.algorithmDistribution());
        populateThreatPieChart(snapshot.threatDistribution());
        populatePriorityBarChart(snapshot.priorityDistribution());
        populateBeforeAfterChart(snapshot.beforeAfterComparison());
        populateRecentActivity(ctx.getHistoryRepository().findRecent(15));
    }

    private void populateRiskPieChart(Map<RiskLevel, Integer> riskDistribution) {
        riskDistributionChart.getData().clear();
        for (Map.Entry<RiskLevel, Integer> entry : riskDistribution.entrySet()) {
            if (entry.getValue() > 0) {
                riskDistributionChart.getData().add(
                        new PieChart.Data(entry.getKey().getDisplayName() + " (" + entry.getValue() + ")", entry.getValue())
                );
            }
        }
    }

    private void populateAlgorithmBarChart(Map<String, Integer> algorithmDistribution) {
        algorithmDistributionChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Assets");
        for (Map.Entry<String, Integer> entry : algorithmDistribution.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        algorithmDistributionChart.getData().add(series);
    }

    private void populateThreatPieChart(Map<QuantumThreatCategory, Integer> threatDistribution) {
        threatDistributionChart.getData().clear();
        for (Map.Entry<QuantumThreatCategory, Integer> entry : threatDistribution.entrySet()) {
            if (entry.getValue() > 0) {
                String shortLabel = switch (entry.getKey()) {
                    case SHOR_VULNERABLE -> "Shor-Vulnerable";
                    case GROVER_IMPACTED -> "Grover-Impacted";
                    case NIST_PQC_STANDARDIZED -> "NIST PQC";
                    case UNASSESSED -> "Unassessed";
                };
                threatDistributionChart.getData().add(
                        new PieChart.Data(shortLabel + " (" + entry.getValue() + ")", entry.getValue())
                );
            }
        }
    }

    private void populatePriorityBarChart(Map<MigrationPriority, Integer> priorityDistribution) {
        priorityDistributionChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Migration Plans");
        for (MigrationPriority priority : MigrationPriority.values()) {
            series.getData().add(new XYChart.Data<>(priority.getDisplayName(), priorityDistribution.getOrDefault(priority, 0)));
        }
        priorityDistributionChart.getData().add(series);
    }

    private void populateBeforeAfterChart(List<BeforeAfterScore> comparison) {
        beforeAfterChart.getData().clear();
        XYChart.Series<String, Number> currentSeries = new XYChart.Series<>();
        currentSeries.setName("Current Risk");

        XYChart.Series<String, Number> projectedSeries = new XYChart.Series<>();
        projectedSeries.setName("Post-Migration");

        // Display up to 10 assets to keep bar labels readable
        int limit = Math.min(10, comparison.size());
        for (int i = 0; i < limit; i++) {
            BeforeAfterScore item = comparison.get(i);
            currentSeries.getData().add(new XYChart.Data<>(item.assetCode(), item.currentScore()));
            projectedSeries.getData().add(new XYChart.Data<>(item.assetCode(), item.projectedScore()));
        }

        beforeAfterChart.getData().add(currentSeries);
        beforeAfterChart.getData().add(projectedSeries);
    }

    private void populateRecentActivity(List<AssessmentEvent> events) {
        recentActivityList.getItems().clear();
        for (AssessmentEvent event : events) {
            String timestamp = event.getCreatedAt() != null ? event.getCreatedAt().format(EVENT_TIME_FORMAT) : "";
            recentActivityList.getItems().add(
                    String.format("[%s] %s — %s (%s)",
                            timestamp, event.getAssetName(), event.getSummary(), event.getEventType())
            );
        }
        if (events.isEmpty()) {
            recentActivityList.getItems().add("No assessment activity recorded yet.");
        }
    }
}
