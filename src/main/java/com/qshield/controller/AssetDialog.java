package com.qshield.controller;

import com.qshield.model.AssetType;
import com.qshield.model.CryptoAlgorithm;
import com.qshield.model.CryptoAsset;
import com.qshield.model.ExposureLevel;
import com.qshield.model.RiskLevel;
import com.qshield.model.SensitivityLevel;
import com.qshield.service.AppContext;
import com.qshield.service.AssetValidationService;
import com.qshield.util.AppConfig;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Modal dialog for creating or editing a {@link CryptoAsset} with input validation.
 */
public final class AssetDialog {

    private AssetDialog() {
    }

    /**
     * Opens a modal form for adding or editing a cryptographic asset.
     *
     * @param existing asset to edit, or {@code null} to create a new asset
     * @return validated {@link CryptoAsset} if saved, or empty if cancelled
     */
    public static Optional<CryptoAsset> show(CryptoAsset existing) {
        AppContext ctx = AppContext.getInstance();
        boolean isEdit = existing != null;

        Dialog<CryptoAsset> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Edit Cryptographic Asset" : "Add Cryptographic Asset");
        dialog.setHeaderText(isEdit
                ? "Update metadata for " + existing.getAssetCode()
                : "Register a cryptographic asset in QShield inventory");

        URL cssUrl = AssetDialog.class.getResource(AppConfig.DARK_THEME_CSS_PATH);
        if (cssUrl != null) {
            dialog.getDialogPane().getStylesheets().add(cssUrl.toExternalForm());
        }

        ButtonType saveButtonType = new ButtonType("Save Asset", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField codeField = new TextField(isEdit ? existing.getAssetCode() : ctx.getAssetService().generateNextAssetCode());
        TextField nameField = new TextField(isEdit ? existing.getAssetName() : "");
        nameField.setPromptText("e.g., External API TLS Gateway");

        ComboBox<AssetType> typeCombo = new ComboBox<>();
        typeCombo.getItems().setAll(AssetType.values());
        typeCombo.setValue(isEdit ? existing.getAssetType() : AssetType.TLS);

        ComboBox<String> algorithmCombo = new ComboBox<>();
        algorithmCombo.setEditable(true);
        List<CryptoAlgorithm> catalog = ctx.getAlgorithmClassificationService().getAllAlgorithms();
        catalog.forEach(a -> algorithmCombo.getItems().add(a.getName()));
        algorithmCombo.setValue(isEdit ? existing.getAlgorithm() : "RSA-2048");

        TextField keySizeField = new TextField(String.valueOf(isEdit ? existing.getKeySize() : 2048));
        algorithmCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                ctx.getAlgorithmRepository().findByNameIgnoreCase(newVal)
                        .ifPresent(alg -> keySizeField.setText(String.valueOf(alg.getDefaultKeyOrParamSize())));
            }
        });

        TextField usageField = new TextField(isEdit ? existing.getUsage() : "");
        usageField.setPromptText("e.g., TLS 1.3 handshake & certificate authentication");

        ComboBox<SensitivityLevel> sensitivityCombo = new ComboBox<>();
        sensitivityCombo.getItems().setAll(SensitivityLevel.values());
        sensitivityCombo.setValue(isEdit ? existing.getDataSensitivity() : SensitivityLevel.HIGH);

        TextField lifetimeField = new TextField(String.valueOf(isEdit ? existing.getDataLifetimeYears() : 10));

        ComboBox<ExposureLevel> exposureCombo = new ComboBox<>();
        exposureCombo.getItems().setAll(ExposureLevel.values());
        exposureCombo.setValue(isEdit ? existing.getExposureLevel() : ExposureLevel.PUBLIC);

        TextField ownerField = new TextField(isEdit ? existing.getOwnerDepartment() : "");
        ownerField.setPromptText("e.g., Infrastructure Security");

        DatePicker datePicker = new DatePicker(isEdit && existing.getDateAdded() != null ? existing.getDateAdded() : LocalDate.now());

        TextArea notesArea = new TextArea(isEdit && existing.getNotes() != null ? existing.getNotes() : "");
        notesArea.setPrefRowCount(3);
        notesArea.setWrapText(true);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #EF4444; -fx-font-weight: bold;");
        errorLabel.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 14, 10, 14));

        grid.add(new Label("Asset ID:"), 0, 0);
        grid.add(codeField, 1, 0);
        grid.add(new Label("Asset Name:"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("Asset Type:"), 0, 2);
        grid.add(typeCombo, 1, 2);
        grid.add(new Label("Algorithm:"), 0, 3);
        grid.add(algorithmCombo, 1, 3);
        grid.add(new Label("Key / Param Size:"), 0, 4);
        grid.add(keySizeField, 1, 4);
        grid.add(new Label("Usage:"), 0, 5);
        grid.add(usageField, 1, 5);
        grid.add(new Label("Data Sensitivity:"), 0, 6);
        grid.add(sensitivityCombo, 1, 6);
        grid.add(new Label("Data Lifetime (yrs):"), 0, 7);
        grid.add(lifetimeField, 1, 7);
        grid.add(new Label("Exposure Level:"), 0, 8);
        grid.add(exposureCombo, 1, 8);
        grid.add(new Label("Owner / Dept:"), 0, 9);
        grid.add(ownerField, 1, 9);
        grid.add(new Label("Date Added:"), 0, 10);
        grid.add(datePicker, 1, 10);
        grid.add(new Label("Notes:"), 0, 11);
        grid.add(notesArea, 1, 11);

        VBox content = new VBox(10, grid, errorLabel);
        content.setPrefWidth(520);
        dialog.getDialogPane().setContent(content);

        // Validate before allowing OK button to close dialog
        javafx.scene.control.Button saveButton = (javafx.scene.control.Button) dialog.getDialogPane().lookupButton(saveButtonType);
        AssetValidationService validator = ctx.getAssetValidationService();

        saveButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            try {
                CryptoAsset candidate = buildAssetFromFields(
                        existing, codeField, nameField, typeCombo, algorithmCombo,
                        keySizeField, usageField, sensitivityCombo, lifetimeField,
                        exposureCombo, ownerField, datePicker, notesArea
                );
                List<String> errors = validator.validate(candidate);
                if (!errors.isEmpty()) {
                    errorLabel.setText(String.join("\n", errors));
                    event.consume();
                }
            } catch (NumberFormatException ex) {
                errorLabel.setText("Key Size and Data Lifetime must be valid whole numbers.");
                event.consume();
            }
        });

        dialog.setResultConverter(btn -> {
            if (btn == saveButtonType) {
                return buildAssetFromFields(
                        existing, codeField, nameField, typeCombo, algorithmCombo,
                        keySizeField, usageField, sensitivityCombo, lifetimeField,
                        exposureCombo, ownerField, datePicker, notesArea
                );
            }
            return null;
        });

        return dialog.showAndWait();
    }

    private static CryptoAsset buildAssetFromFields(
            CryptoAsset existing,
            TextField codeField,
            TextField nameField,
            ComboBox<AssetType> typeCombo,
            ComboBox<String> algorithmCombo,
            TextField keySizeField,
            TextField usageField,
            ComboBox<SensitivityLevel> sensitivityCombo,
            TextField lifetimeField,
            ComboBox<ExposureLevel> exposureCombo,
            TextField ownerField,
            DatePicker datePicker,
            TextArea notesArea
    ) {
        CryptoAsset asset = new CryptoAsset();
        if (existing != null) {
            asset.setId(existing.getId());
            asset.setLatestRiskScore(existing.getLatestRiskScore());
            asset.setLatestRiskLevel(existing.getLatestRiskLevel());
            asset.setMigrationStatus(existing.getMigrationStatus());
        }
        asset.setAssetCode(codeField.getText().trim());
        asset.setAssetName(nameField.getText().trim());
        asset.setAssetType(typeCombo.getValue());
        String algText = algorithmCombo.getEditor().getText();
        asset.setAlgorithm(algText != null && !algText.isBlank() ? algText.trim() : algorithmCombo.getValue());
        asset.setKeySize(Integer.parseInt(keySizeField.getText().trim()));
        asset.setUsage(usageField.getText().trim());
        asset.setDataSensitivity(sensitivityCombo.getValue());
        asset.setDataLifetimeYears(Integer.parseInt(lifetimeField.getText().trim()));
        asset.setExposureLevel(exposureCombo.getValue());
        asset.setOwnerDepartment(ownerField.getText().trim());
        asset.setDateAdded(datePicker.getValue() != null ? datePicker.getValue() : LocalDate.now());
        asset.setNotes(notesArea.getText().trim());
        return asset;
    }
}
