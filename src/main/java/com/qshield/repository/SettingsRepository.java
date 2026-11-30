package com.qshield.repository;

import com.qshield.database.DataAccessException;
import com.qshield.database.DatabaseManager;
import com.qshield.model.AppSettings;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * JDBC repository for persistent application settings stored in {@code app_settings}.
 */
public class SettingsRepository {

    private static final String KEY_ORG_NAME = "organization_name";
    private static final String KEY_QUANTUM_HORIZON = "quantum_horizon_years";
    private static final String KEY_AUTO_ASSESS = "auto_assess_on_save";
    private static final String KEY_REPORT_DIR = "default_report_directory";
    public static final String KEY_INITIAL_SEED_DONE = "initial_seed_completed";

    private final DatabaseManager dbManager;

    public SettingsRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public Optional<String> getValue(String key) {
        String sql = "SELECT setting_value FROM app_settings WHERE setting_key = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.ofNullable(rs.getString("setting_value"));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to read setting: " + key, e);
        }
    }

    public void setValue(String key, String value) {
        String sql = """
                INSERT INTO app_settings (setting_key, setting_value)
                VALUES (?, ?)
                ON CONFLICT(setting_key) DO UPDATE SET setting_value = excluded.setting_value
                """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, value);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to save setting: " + key, e);
        }
    }

    public AppSettings loadSettings() {
        AppSettings settings = new AppSettings();
        getValue(KEY_ORG_NAME).ifPresent(settings::setOrganizationName);
        getValue(KEY_QUANTUM_HORIZON).ifPresent(val -> {
            try {
                settings.setQuantumHorizonYears(Integer.parseInt(val));
            } catch (NumberFormatException ignored) {
                // Keep default value if stored value is malformed.
            }
        });
        getValue(KEY_AUTO_ASSESS).ifPresent(val -> settings.setAutoAssessOnSave(Boolean.parseBoolean(val)));
        getValue(KEY_REPORT_DIR).ifPresent(settings::setDefaultReportDirectory);
        return settings;
    }

    public void saveSettings(AppSettings settings) {
        setValue(KEY_ORG_NAME, settings.getOrganizationName());
        setValue(KEY_QUANTUM_HORIZON, String.valueOf(settings.getQuantumHorizonYears()));
        setValue(KEY_AUTO_ASSESS, String.valueOf(settings.isAutoAssessOnSave()));
        setValue(KEY_REPORT_DIR, settings.getDefaultReportDirectory());
    }
}
