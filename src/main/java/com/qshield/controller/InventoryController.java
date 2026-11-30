package com.qshield.controller;

import com.qshield.model.AssetType;
import com.qshield.model.CryptoAlgorithm;
import com.qshield.model.CryptoAsset;
import com.qshield.model.ExposureLevel;
import com.qshield.model.RiskLevel;
import com.qshield.model.SensitivityLevel;
import com.qshield.service.AppContext;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Controller for Module 2: Cryptographic Asset Inventory (CRUD, search, filters, and inspector).
 */
public class InventoryController implements RefreshableView {

    @FXML private TextField searchField;
    @FXML private ComboBox<AssetType> categoryFilterCombo;
    @FXML private ComboBox<String> algorithmFilterCombo;
    @FXML private ComboBox<RiskLevel> riskFilterCombo;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Label countStatusLabel;

    @FXML private TableView<CryptoAsset> assetTable;
    @FXML private TableColumn<CryptoAsset, String> codeColumn;
    @FXML private TableColumn<CryptoAsset, String> nameColumn;
    @FXML private TableColumn<CryptoAsset, AssetType> typeColumn;
    @FXML private TableColumn<CryptoAsset, String> algorithmColumn;
    @FXML private TableColumn<CryptoAsset, Number> keySizeColumn;
    @FXML private TableColumn<CryptoAsset, SensitivityLevel> sensitivityColumn;
    @FXML private TableColumn<CryptoAsset, Number> lifetimeColumn;
    @FXML private TableColumn<CryptoAsset, ExposureLevel> exposureColumn;
    @FXML private TableColumn<CryptoAsset, String> riskColumn;
    @FXML private TableColumn<CryptoAsset, String> ownerColumn;

    @FXML private Label detailThreatBadge;
    @FXML private Label detailCodeLabel;
    @FXML private Label detailNameLabel;
    @FXML private Label detailTypeLabel;
    @FXML private Label detailAlgorithmLabel;
    @FXML private Label detailKeySizeLabel;
    @FXML private Label detailSensitivityLabel;
    @FXML private Label detailLifetimeLabel;
    @FXML private Label detailExposureLabel;
    @FXML private Label detailOwnerLabel;
    @FXML private Label detailDateLabel;
    @FXML private Label detailUsageLabel;
    @FXML private Label detailNotesLabel;

    private final ObservableList<CryptoAsset> displayedAssets = FXCollections.observableArrayList();
    private boolean initializingFilters = false;

    @FXML
    public void initialize() {
        configureTableColumns();
        configureFilterCombos();

        assetTable.setItems(displayedAssets);
        assetTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            boolean hasSelection = newSel != null;
            editButton.setDisable(!hasSelection);
            deleteButton.setDisable(!hasSelection);
            populateInspector(newSel);
        });

        searchField.textProperty().addListener((obs, o, n) -> applyFilters());
        categoryFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());
        algorithmFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());
        riskFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());

        onViewActivated();
    }

    @Override
    public void onViewActivated() {
        refreshAlgorithmFilterChoices();
        applyFilters();
    }

    private void configureTableColumns() {
        codeColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAssetCode()));
        nameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAssetName()));
        typeColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getAssetType()));
        algorithmColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAlgorithm()));
        keySizeColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getKeySize()));
        sensitivityColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getDataSensitivity()));
        lifetimeColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getDataLifetimeYears()));
        exposureColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getExposureLevel()));
        riskColumn.setCellValueFactory(cell -> {
            Integer score = cell.getValue().getLatestRiskScore();
            RiskLevel level = cell.getValue().getLatestRiskLevel();
            String text = (score != null && level != null)
                    ? score + " (" + level.getDisplayName() + ")"
                    : "Pending";
            return new SimpleStringProperty(text);
        });
        ownerColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getOwnerDepartment()));
    }

    private void configureFilterCombos() {
        initializingFilters = true;

        categoryFilterCombo.getItems().clear();
        categoryFilterCombo.getItems().add(null);
        categoryFilterCombo.getItems().addAll(AssetType.values());
        categoryFilterCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(AssetType object) {
                return object == null ? "All Categories" : object.getDisplayName();
            }

            @Override
            public AssetType fromString(String string) {
                return null;
            }
        });
        categoryFilterCombo.setValue(null);

        riskFilterCombo.getItems().clear();
        riskFilterCombo.getItems().add(null);
        riskFilterCombo.getItems().addAll(RiskLevel.values());
        riskFilterCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(RiskLevel object) {
                return object == null ? "All Risks" : object.getDisplayName();
            }

            @Override
            public RiskLevel fromString(String string) {
                return null;
            }
        });
        riskFilterCombo.setValue(null);

        initializingFilters = false;
    }

    private void refreshAlgorithmFilterChoices() {
        initializingFilters = true;
        String current = algorithmFilterCombo.getValue();
        Set<String> choices = new LinkedHashSet<>();
        choices.add("All");
        AppContext ctx = AppContext.getInstance();
        ctx.getAlgorithmClassificationService().getAllAlgorithms().forEach(a -> choices.add(a.getName()));
        ctx.getAssetService().getAllAssets().forEach(a -> choices.add(a.getAlgorithm()));

        algorithmFilterCombo.getItems().setAll(choices);
        algorithmFilterCombo.setValue(choices.contains(current) ? current : "All");
        initializingFilters = false;
    }

    private void applyFilters() {
        if (initializingFilters) {
            return;
        }
        AppContext ctx = AppContext.getInstance();
        List<CryptoAsset> results = ctx.getAssetService().searchAndFilter(
                searchField.getText(),
                categoryFilterCombo.getValue(),
                algorithmFilterCombo.getValue(),
                riskFilterCombo.getValue()
        );
        displayedAssets.setAll(results);
        countStatusLabel.setText(results.size() + " cryptographic asset(s) displayed");
        if (!results.isEmpty() && assetTable.getSelectionModel().getSelectedItem() == null) {
            assetTable.getSelectionModel().selectFirst();
        } else if (results.isEmpty()) {
            populateInspector(null);
        }
    }

    @FXML
    private void handleResetFilters() {
        initializingFilters = true;
        searchField.clear();
        categoryFilterCombo.setValue(null);
        algorithmFilterCombo.setValue("All");
        riskFilterCombo.setValue(null);
        initializingFilters = false;
        applyFilters();
    }

    @FXML
    private void handleAddAsset() {
        Optional<CryptoAsset> created = AssetDialog.show(null);
        created.ifPresent(asset -> {
            try {
                CryptoAsset saved = AppContext.getInstance().getAssetService().createAsset(asset);
                refreshAlgorithmFilterChoices();
                applyFilters();
                assetTable.getSelectionModel().select(saved);
            } catch (RuntimeException ex) {
                showError("Failed to Save Asset", ex.getMessage());
            }
        });
    }

    @FXML
    private void handleEditAsset() {
        CryptoAsset selected = assetTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        Optional<CryptoAsset> updated = AssetDialog.show(selected);
        updated.ifPresent(asset -> {
            try {
                AppContext.getInstance().getAssetService().updateAsset(asset);
                refreshAlgorithmFilterChoices();
                applyFilters();
                assetTable.getItems().stream()
                        .filter(a -> a.getId() == asset.getId())
                        .findFirst()
                        .ifPresent(a -> assetTable.getSelectionModel().select(a));
            } catch (RuntimeException ex) {
                showError("Failed to Update Asset", ex.getMessage());
            }
        });
    }

    @FXML
    private void handleDeleteAsset() {
        CryptoAsset selected = assetTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Asset");
        confirm.setHeaderText("Delete " + selected.getAssetCode() + " (" + selected.getAssetName() + ")?");
        confirm.setContentText("This permanently removes the asset and any linked assessment or migration plan from SQLite.");
        Optional<ButtonType> choice = confirm.showAndWait();
        if (choice.isPresent() && choice.get() == ButtonType.OK) {
            AppContext.getInstance().getAssetService().deleteAsset(selected);
            refreshAlgorithmFilterChoices();
            applyFilters();
        }
    }

    private void populateInspector(CryptoAsset asset) {
        if (asset == null) {
            detailThreatBadge.setText("No Selection");
            detailThreatBadge.getStyleClass().setAll("badge-cyan");
            detailCodeLabel.setText("-");
            detailNameLabel.setText("-");
            detailTypeLabel.setText("-");
            detailAlgorithmLabel.setText("-");
            detailKeySizeLabel.setText("-");
            detailSensitivityLabel.setText("-");
            detailLifetimeLabel.setText("-");
            detailExposureLabel.setText("-");
            detailOwnerLabel.setText("-");
            detailDateLabel.setText("-");
            detailUsageLabel.setText("Select an asset from the table to view full metadata.");
            detailNotesLabel.setText("-");
            return;
        }

        CryptoAlgorithm alg = AppContext.getInstance()
                .getAlgorithmClassificationService()
                .classify(asset.getAlgorithm(), asset.getKeySize());

        detailThreatBadge.setText(switch (alg.getQuantumThreatCategory()) {
            case SHOR_VULNERABLE -> "Shor-Vulnerable";
            case GROVER_IMPACTED -> "Grover-Impacted";
            case NIST_PQC_STANDARDIZED -> "NIST PQC";
            case UNASSESSED -> "Unassessed";
        });
        detailThreatBadge.getStyleClass().setAll(switch (alg.getQuantumThreatCategory()) {
            case SHOR_VULNERABLE -> "badge-critical";
            case GROVER_IMPACTED -> "badge-warning";
            case NIST_PQC_STANDARDIZED -> "badge-safe";
            case UNASSESSED -> "badge-high";
        });

        detailCodeLabel.setText(asset.getAssetCode());
        detailNameLabel.setText(asset.getAssetName());
        detailTypeLabel.setText(asset.getAssetType().getDisplayName());
        detailAlgorithmLabel.setText(asset.getAlgorithm());
        detailKeySizeLabel.setText(String.valueOf(asset.getKeySize()));
        detailSensitivityLabel.setText(asset.getDataSensitivity().getDisplayName());
        detailLifetimeLabel.setText(asset.getDataLifetimeYears() + " years");
        detailExposureLabel.setText(asset.getExposureLevel().getDisplayName());
        detailOwnerLabel.setText(asset.getOwnerDepartment());
        detailDateLabel.setText(asset.getDateAdded() != null ? asset.getDateAdded().toString() : "-");
        detailUsageLabel.setText(asset.getUsage());
        detailNotesLabel.setText(asset.getNotes() != null && !asset.getNotes().isBlank() ? asset.getNotes() : "None");
    }

    private static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
