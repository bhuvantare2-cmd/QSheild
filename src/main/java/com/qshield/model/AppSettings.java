package com.qshield.model;

/**
 * Persistent application preferences stored in SQLite {@code app_settings}.
 */
public class AppSettings {

    private String organizationName = "University Security Lab";
    private int quantumHorizonYears = 10;
    private boolean autoAssessOnSave = true;
    private String defaultReportDirectory = System.getProperty("user.home");

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public int getQuantumHorizonYears() {
        return quantumHorizonYears;
    }

    public void setQuantumHorizonYears(int quantumHorizonYears) {
        this.quantumHorizonYears = quantumHorizonYears;
    }

    public boolean isAutoAssessOnSave() {
        return autoAssessOnSave;
    }

    public void setAutoAssessOnSave(boolean autoAssessOnSave) {
        this.autoAssessOnSave = autoAssessOnSave;
    }

    public String getDefaultReportDirectory() {
        return defaultReportDirectory;
    }

    public void setDefaultReportDirectory(String defaultReportDirectory) {
        this.defaultReportDirectory = defaultReportDirectory;
    }
}
