package com.qshield.controller;

import com.qshield.model.RiskAssessment;
import com.qshield.model.RiskLevel;
import com.qshield.service.AppContext;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;

/**
 * Controller for Module 3: Quantum Risk Assessment Engine & Explainable Score Breakdown.
 */
public class RiskAssessmentController implements RefreshableView {

    @FXML private Label summaryBannerLabel;
    @FXML private Label averageScoreBadge;

    @FXML private TableView<RiskAssessment> assessmentTable;
    @FXML private TableColumn<RiskAssessment, String> codeCol;
    @FXML private TableColumn<RiskAssessment, String> nameCol;
    @FXML private TableColumn<RiskAssessment, String> algCol;
    @FXML private TableColumn<RiskAssessment, String> threatCol;
    @FXML private TableColumn<RiskAssessment, Number> scoreCol;
    @FXML private TableColumn<RiskAssessment, String> levelCol;
    @FXML private TableColumn<RiskAssessment, String> urgencyCol;

    @FXML private Label detailAssetLabel;
    @FXML private Label detailRiskBadge;
    @FXML private Label detailScoreLabel;
    @FXML private ProgressBar scoreProgressBar;
    @FXML private Label factorBaseLabel;
    @FXML private Label factorKeyLabel;
    @FXML private Label factorSensitivityLabel;
    @FXML private Label factorLifetimeLabel;
    @FXML private Label factorExposureLabel;
    @FXML private Label factorHndlLabel;
    @FXML private Label detailExplanationLabel;

    private final ObservableList<RiskAssessment> assessments = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        codeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAssetCode()));
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAssetName()));
        algCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAlgorithm()));
        threatCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getQuantumThreatCategory().getDisplayName()));
        scoreCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getTotalScore()));
        levelCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRiskLevel().getDisplayName()));
        urgencyCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMigrationUrgency()));

        assessmentTable.setItems(assessments);
        assessmentTable.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> showDetails(n));

        onViewActivated();
    }

    @Override
    public void onViewActivated() {
        List<RiskAssessment> list = AppContext.getInstance().getRiskAssessmentService().getAllAssessments();
        int assetCount = AppContext.getInstance().getAssetRepository().countAll();
        if (list.size() < assetCount) {
            list = AppContext.getInstance().getRiskAssessmentService().assessAllAssets();
        }
        loadResults(list);
    }

    @FXML
    private void handleReassessAll() {
        List<RiskAssessment> refreshed = AppContext.getInstance().getRiskAssessmentService().assessAllAssets();
        loadResults(refreshed);
    }

    private void loadResults(List<RiskAssessment> list) {
        assessments.setAll(list);
        double avg = list.stream().mapToInt(RiskAssessment::getTotalScore).average().orElse(0.0);
        long urgentCount = list.stream()
                .filter(r -> r.getRiskLevel() == RiskLevel.CRITICAL || r.getRiskLevel() == RiskLevel.HIGH)
                .count();

        averageScoreBadge.setText(String.format("Avg Score: %.1f / 100", avg));
        summaryBannerLabel.setText(String.format(
                "%d assessed asset(s) | %d High/Critical priority asset(s). Scores model relative transition priority, not real-world attack probability.",
                list.size(), urgentCount
        ));

        if (!list.isEmpty()) {
            assessmentTable.getSelectionModel().selectFirst();
        } else {
            showDetails(null);
        }
    }

    private void showDetails(RiskAssessment r) {
        if (r == null) {
            detailAssetLabel.setText("No Asset Selected");
            detailRiskBadge.setText("-");
            detailScoreLabel.setText("0 / 100");
            scoreProgressBar.setProgress(0.0);
            factorBaseLabel.setText("0");
            factorKeyLabel.setText("0");
            factorSensitivityLabel.setText("0");
            factorLifetimeLabel.setText("0");
            factorExposureLabel.setText("0");
            factorHndlLabel.setText("0");
            detailExplanationLabel.setText("Select an assessed asset to view its transparent calculation breakdown.");
            return;
        }

        detailAssetLabel.setText(r.getAssetCode() + " — " + r.getAssetName());
        detailRiskBadge.setText(r.getRiskLevel().getDisplayName());
        detailRiskBadge.getStyleClass().setAll(switch (r.getRiskLevel()) {
            case LOW -> "badge-low";
            case MODERATE -> "badge-moderate";
            case HIGH -> "badge-high";
            case CRITICAL -> "badge-critical";
        });

        detailScoreLabel.setText(r.getTotalScore() + " / 100");
        scoreProgressBar.setProgress(r.getTotalScore() / 100.0);
        factorBaseLabel.setText("+" + r.getAlgorithmBaseScore() + " pts");
        factorKeyLabel.setText((r.getKeySizeAdjustment() >= 0 ? "+" : "") + r.getKeySizeAdjustment() + " pts");
        factorSensitivityLabel.setText("+" + r.getSensitivityScore() + " pts");
        factorLifetimeLabel.setText("+" + r.getLifetimeScore() + " pts");
        factorExposureLabel.setText("+" + r.getExposureScore() + " pts");
        factorHndlLabel.setText("+" + r.getHndlBonusScore() + " pts");
        detailExplanationLabel.setText(r.getExplanation());
    }
}
