package com.qshield.controller;

import com.qshield.model.CryptoAlgorithm;
import com.qshield.model.CryptoAsset;
import com.qshield.model.MigrationRecommendation;
import com.qshield.model.QuantumThreatCategory;
import com.qshield.service.AppContext;
import com.qshield.service.PqcRecommendationService.RoadmapStep;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Locale;

/**
 * Controller for Modules 4 & 5: PQC Migration Recommendations, 7-Step Roadmap,
 * and NIST Cryptographic Algorithm Classification Catalog.
 */
public class PqcMigrationController implements RefreshableView {

    // Tab 1: Asset Recommendations
    @FXML private TableView<MigrationRecommendation> recommendationTable;
    @FXML private TableColumn<MigrationRecommendation, String> recCodeCol;
    @FXML private TableColumn<MigrationRecommendation, String> recAssetCol;
    @FXML private TableColumn<MigrationRecommendation, String> recCurrentCol;
    @FXML private TableColumn<MigrationRecommendation, String> recRiskCol;
    @FXML private TableColumn<MigrationRecommendation, String> recTargetCol;
    @FXML private TableColumn<MigrationRecommendation, String> recPriorityCol;
    @FXML private TableColumn<MigrationRecommendation, String> recComplexityCol;

    @FXML private Label recDetailTitle;
    @FXML private Label recPriorityBadge;
    @FXML private Label recTargetLabel;
    @FXML private Label recRationaleLabel;
    @FXML private Label recPurposeNoteLabel;
    @FXML private Label recPerfLabel;
    @FXML private Label recCompatLabel;

    // Tab 2: 7-Step Roadmap
    @FXML private TableView<RoadmapStep> roadmapTable;
    @FXML private TableColumn<RoadmapStep, Number> roadStepCol;
    @FXML private TableColumn<RoadmapStep, String> roadPhaseCol;
    @FXML private TableColumn<RoadmapStep, String> roadObjectiveCol;
    @FXML private TableColumn<RoadmapStep, String> roadActivitiesCol;

    // Tab 3: Algorithm Classification Catalog
    @FXML private TextField algSearchField;
    @FXML private ComboBox<QuantumThreatCategory> threatFilterCombo;
    @FXML private Label algCountLabel;

    @FXML private TableView<CryptoAlgorithm> algorithmTable;
    @FXML private TableColumn<CryptoAlgorithm, String> algNameCol;
    @FXML private TableColumn<CryptoAlgorithm, String> algFamilyCol;
    @FXML private TableColumn<CryptoAlgorithm, String> algPurposeCol;
    @FXML private TableColumn<CryptoAlgorithm, Number> algBitsCol;
    @FXML private TableColumn<CryptoAlgorithm, String> algThreatCol;

    @FXML private Label algDetailTitle;
    @FXML private Label algThreatBadge;
    @FXML private Label algDetailFamily;
    @FXML private Label algDetailPurpose;
    @FXML private Label algDetailStatus;
    @FXML private Label algDetailClassical;
    @FXML private Label algDetailExplanation;
    @FXML private Label algDetailAction;
    @FXML private Label algDetailRef;

    private final ObservableList<MigrationRecommendation> recommendations = FXCollections.observableArrayList();
    private final ObservableList<CryptoAlgorithm> filteredAlgorithms = FXCollections.observableArrayList();
    private List<CryptoAlgorithm> allAlgorithms = List.of();

    @FXML
    public void initialize() {
        configureRecommendationTab();
        configureRoadmapTab();
        configureCatalogTab();
        onViewActivated();
    }

    @Override
    public void onViewActivated() {
        AppContext ctx = AppContext.getInstance();
        int horizon = ctx.getSettingsRepository().loadSettings().getQuantumHorizonYears();
        List<CryptoAsset> assets = ctx.getAssetService().getAllAssets();
        List<MigrationRecommendation> recs = ctx.getPqcRecommendationService().generateRecommendations(assets, horizon);
        recommendations.setAll(recs);
        if (!recs.isEmpty()) {
            recommendationTable.getSelectionModel().selectFirst();
        } else {
            showRecommendationDetails(null);
        }

        allAlgorithms = ctx.getAlgorithmClassificationService().getAllAlgorithms();
        applyCatalogFilter();
    }

    private void configureRecommendationTab() {
        recCodeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAssetCode()));
        recAssetCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAssetName()));
        recCurrentCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCurrentAlgorithm()));
        recRiskCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getRiskScore() + " (" + c.getValue().getRiskLevel().getDisplayName() + ")"));
        recTargetCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRecommendedTarget()));
        recPriorityCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSuggestedPriority().getDisplayName()));
        recComplexityCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMigrationComplexity()));

        recommendationTable.setItems(recommendations);
        recommendationTable.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> showRecommendationDetails(n));
    }

    private void configureRoadmapTab() {
        roadStepCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().stepNumber()));
        roadPhaseCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().phaseName()));
        roadObjectiveCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().objective()));
        roadActivitiesCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().keyActivities()));
        roadmapTable.getItems().setAll(AppContext.getInstance().getPqcRecommendationService().getActionableRoadmap());
    }

    private void configureCatalogTab() {
        algNameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        algFamilyCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFamily().getDisplayName()));
        algPurposeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPurpose().getDisplayName()));
        algBitsCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getClassicalSecurityBits()));
        algThreatCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getQuantumThreatCategory().getDisplayName()));

        algorithmTable.setItems(filteredAlgorithms);
        algorithmTable.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> showAlgorithmDetails(n));

        threatFilterCombo.getItems().add(null);
        threatFilterCombo.getItems().addAll(QuantumThreatCategory.values());
        threatFilterCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(QuantumThreatCategory cat) {
                return cat == null ? "All Threat Classifications" : cat.getDisplayName();
            }

            @Override
            public QuantumThreatCategory fromString(String s) {
                return null;
            }
        });
        threatFilterCombo.setValue(null);

        algSearchField.textProperty().addListener((obs, o, n) -> applyCatalogFilter());
        threatFilterCombo.valueProperty().addListener((obs, o, n) -> applyCatalogFilter());
    }

    private void applyCatalogFilter() {
        String query = algSearchField.getText() == null ? "" : algSearchField.getText().trim().toLowerCase(Locale.ROOT);
        QuantumThreatCategory threatFilter = threatFilterCombo.getValue();

        List<CryptoAlgorithm> matched = allAlgorithms.stream()
                .filter(a -> threatFilter == null || a.getQuantumThreatCategory() == threatFilter)
                .filter(a -> query.isEmpty()
                        || a.getName().toLowerCase(Locale.ROOT).contains(query)
                        || a.getFamily().getDisplayName().toLowerCase(Locale.ROOT).contains(query)
                        || a.getPurpose().getDisplayName().toLowerCase(Locale.ROOT).contains(query)
                        || a.getStandardizationStatus().toLowerCase(Locale.ROOT).contains(query))
                .toList();

        filteredAlgorithms.setAll(matched);
        algCountLabel.setText(matched.size() + " algorithms");
        if (!matched.isEmpty()) {
            algorithmTable.getSelectionModel().selectFirst();
        } else {
            showAlgorithmDetails(null);
        }
    }

    private void showRecommendationDetails(MigrationRecommendation rec) {
        if (rec == null) {
            recDetailTitle.setText("Recommendation Details");
            recPriorityBadge.setText("-");
            recTargetLabel.setText("-");
            recRationaleLabel.setText("Select an asset recommendation to view migration guidance.");
            recPurposeNoteLabel.setText("-");
            recPerfLabel.setText("-");
            recCompatLabel.setText("-");
            return;
        }
        recDetailTitle.setText(rec.getAssetCode() + " — " + rec.getAssetName());
        recPriorityBadge.setText(rec.getSuggestedPriority().getDisplayName() + " Priority");
        recPriorityBadge.getStyleClass().setAll(switch (rec.getSuggestedPriority()) {
            case CRITICAL -> "badge-critical";
            case HIGH -> "badge-high";
            case MEDIUM -> "badge-moderate";
            case LOW -> "badge-safe";
        });
        recTargetLabel.setText(rec.getRecommendedTarget());
        recRationaleLabel.setText(rec.getRationale());
        recPurposeNoteLabel.setText(rec.getPurposeAndInterchangeabilityNote());
        recPerfLabel.setText(rec.getSizeAndPerformanceImpact());
        recCompatLabel.setText("Complexity: " + rec.getMigrationComplexity() + "\n" + rec.getCompatibilityConsiderations());
    }

    private void showAlgorithmDetails(CryptoAlgorithm alg) {
        if (alg == null) {
            algDetailTitle.setText("Algorithm Analysis");
            algThreatBadge.setText("-");
            algDetailFamily.setText("-");
            algDetailPurpose.setText("-");
            algDetailStatus.setText("-");
            algDetailClassical.setText("-");
            algDetailExplanation.setText("Select an algorithm to inspect its classification and quantum posture.");
            algDetailAction.setText("-");
            algDetailRef.setText("-");
            return;
        }

        algDetailTitle.setText(alg.getName());
        algThreatBadge.setText(switch (alg.getQuantumThreatCategory()) {
            case SHOR_VULNERABLE -> "Shor-Vulnerable";
            case GROVER_IMPACTED -> "Grover-Impacted";
            case NIST_PQC_STANDARDIZED -> "NIST PQC";
            case UNASSESSED -> "Unassessed";
        });
        algThreatBadge.getStyleClass().setAll(switch (alg.getQuantumThreatCategory()) {
            case SHOR_VULNERABLE -> "badge-critical";
            case GROVER_IMPACTED -> "badge-warning";
            case NIST_PQC_STANDARDIZED -> "badge-safe";
            case UNASSESSED -> "badge-high";
        });

        algDetailFamily.setText(alg.getFamily().getDisplayName());
        algDetailPurpose.setText(alg.getPurpose().getDisplayName());
        algDetailStatus.setText(alg.getStandardizationStatus());
        algDetailClassical.setText(alg.getClassicalSecuritySummary());
        algDetailExplanation.setText(alg.getTechnicalExplanation());
        algDetailAction.setText(alg.getRecommendedMigrationAction());
        algDetailRef.setText(alg.getReferenceSource());
    }
}
