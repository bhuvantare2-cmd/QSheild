package com.qshield.controller;

import com.qshield.model.AppSettings;
import com.qshield.security.CryptoProviderInitializer;
import com.qshield.service.AppContext;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * Controller for persistent application settings and runtime/database diagnostics.
 */
public class SettingsController implements RefreshableView {

    @FXML private TextField orgNameField;
    @FXML private TextField horizonYearsField;
    @FXML private TextField reportDirField;
    @FXML private CheckBox autoAssessCheck;
    @FXML private Label saveStatusLabel;
    @FXML private Label dbPathLabel;
    @FXML private Label bcStatusLabel;
    @FXML private Label javaRuntimeLabel;

    @FXML
    public void initialize() {
        onViewActivated();
    }

    @Override
    public void onViewActivated() {
        AppContext ctx = AppContext.getInstance();
        AppSettings settings = ctx.getSettingsRepository().loadSettings();

        orgNameField.setText(settings.getOrganizationName());
        horizonYearsField.setText(String.valueOf(settings.getQuantumHorizonYears()));
        reportDirField.setText(settings.getDefaultReportDirectory());
        autoAssessCheck.setSelected(settings.isAutoAssessOnSave());

        dbPathLabel.setText(ctx.getDatabaseManager().getDatabasePath().toAbsolutePath().toString());
        bcStatusLabel.setText(CryptoProviderInitializer.getBouncyCastleStatus());
        javaRuntimeLabel.setText("Java " + System.getProperty("java.version") + " (" + System.getProperty("os.name") + ")");
        saveStatusLabel.setText("");
    }

    @FXML
    private void handleSaveSettings() {
        try {
            int horizon = Integer.parseInt(horizonYearsField.getText().trim());
            if (horizon < 1 || horizon > 50) {
                saveStatusLabel.setText("Horizon years must be between 1 and 50.");
                return;
            }
            String orgName = orgNameField.getText().trim();
            if (orgName.isBlank()) {
                saveStatusLabel.setText("Organization name cannot be blank.");
                return;
            }

            AppSettings settings = new AppSettings();
            settings.setOrganizationName(orgName);
            settings.setQuantumHorizonYears(horizon);
            settings.setDefaultReportDirectory(reportDirField.getText().trim());
            settings.setAutoAssessOnSave(autoAssessCheck.isSelected());

            AppContext.getInstance().getSettingsRepository().saveSettings(settings);
            saveStatusLabel.setText("Settings saved to SQLite.");
        } catch (NumberFormatException ex) {
            saveStatusLabel.setText("Horizon years must be a whole number.");
        }
    }
}
