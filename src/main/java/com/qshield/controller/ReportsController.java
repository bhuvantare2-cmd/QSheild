package com.qshield.controller;

import com.qshield.model.MigrationRecommendation;
import com.qshield.report.ReportData;
import com.qshield.service.AppContext;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Controller for Module 7: Asset Assessment Reports (live preview, CSV & PDF export).
 */
public class ReportsController implements RefreshableView {

    private static final DateTimeFormatter META_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private Label reportMetaLabel;
    @FXML private Label summaryTotalLabel;
    @FXML private Label summaryVulnerableLabel;
    @FXML private Label summaryAvgScoreLabel;
    @FXML private Label summaryProgressLabel;
    @FXML private Label exportStatusLabel;

    @FXML private TableView<MigrationRecommendation> previewTable;
    @FXML private TableColumn<MigrationRecommendation, String> prevCodeCol;
    @FXML private TableColumn<MigrationRecommendation, String> prevNameCol;
    @FXML private TableColumn<MigrationRecommendation, String> prevAlgCol;
    @FXML private TableColumn<MigrationRecommendation, String> prevThreatCol;
    @FXML private TableColumn<MigrationRecommendation, String> prevScoreCol;
    @FXML private TableColumn<MigrationRecommendation, String> prevTargetCol;
    @FXML private TableColumn<MigrationRecommendation, String> prevPriorityCol;

    private final ObservableList<MigrationRecommendation> rows = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        prevCodeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAssetCode()));
        prevNameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAssetName()));
        prevAlgCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCurrentAlgorithm()));
        prevThreatCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getQuantumThreatCategory().getDisplayName()));
        prevScoreCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getRiskScore() + " (" + c.getValue().getRiskLevel().getDisplayName() + ")"));
        prevTargetCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRecommendedTarget()));
        prevPriorityCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSuggestedPriority().getDisplayName()));

        previewTable.setItems(rows);
        onViewActivated();
    }

    @Override
    public void onViewActivated() {
        ReportData data = AppContext.getInstance().getReportService().buildReportData();
        reportMetaLabel.setText(String.format(
                "Organization: %s | Generated Preview: %s | Includes Inventory, Risk Breakdown, Recommendations & 7-Step Roadmap",
                data.organizationName(), data.generatedAt().format(META_FMT)));

        summaryTotalLabel.setText("Assets: " + data.summary().totalAssets());
        summaryVulnerableLabel.setText("Quantum-Vulnerable: " + data.summary().quantumVulnerableAssets());
        summaryAvgScoreLabel.setText(String.format("Avg Risk: %.1f/100", data.summary().averageRiskScore()));
        summaryProgressLabel.setText(String.format("Migration Progress: %.0f%%", data.summary().migrationProgressRatio() * 100.0));

        rows.setAll(data.recommendations());
        exportStatusLabel.setText("");
    }

    @FXML
    private void handleExportCsv() {
        File target = chooseOutputFile("Export QShield CSV Report", "qshield-report-" + LocalDate.now() + ".csv",
                "CSV Files (*.csv)", "*.csv");
        if (target == null) {
            return;
        }
        try {
            AppContext.getInstance().getReportService().exportCsv(target.toPath());
            exportStatusLabel.setText("CSV exported: " + target.getAbsolutePath());
        } catch (IOException ex) {
            showError("CSV Export Failed", ex.getMessage());
        }
    }

    @FXML
    private void handleExportPdf() {
        File target = chooseOutputFile("Export QShield PDF Report", "qshield-report-" + LocalDate.now() + ".pdf",
                "PDF Documents (*.pdf)", "*.pdf");
        if (target == null) {
            return;
        }
        try {
            AppContext.getInstance().getReportService().exportPdf(target.toPath());
            exportStatusLabel.setText("PDF exported: " + target.getAbsolutePath());
        } catch (IOException ex) {
            showError("PDF Export Failed", ex.getMessage());
        }
    }

    private File chooseOutputFile(String title, String defaultFileName, String filterDesc, String filterExt) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.setInitialFileName(defaultFileName);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(filterDesc, filterExt));

        String configuredDir = AppContext.getInstance().getSettingsRepository().loadSettings().getDefaultReportDirectory();
        if (configuredDir != null && !configuredDir.isBlank()) {
            Path dir = Paths.get(configuredDir);
            if (Files.isDirectory(dir)) {
                chooser.setInitialDirectory(dir.toFile());
            }
        }
        return chooser.showSaveDialog(previewTable.getScene().getWindow());
    }

    private static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
