package com.qshield.model;

/**
 * Represents the eight primary navigation sections in the QShield desktop sidebar.
 */
public enum NavSection {
    DASHBOARD("Dashboard", "Quantum risk posture, asset metrics, and recent activity", "/fxml/dashboard.fxml"),
    ASSET_INVENTORY("Asset Inventory", "Manage cryptographic assets, metadata, and search filters", "/fxml/inventory.fxml"),
    RISK_ASSESSMENT("Risk Assessment", "Explainable 0-100 quantum risk scoring and factor breakdown", "/fxml/risk_assessment.fxml"),
    PQC_MIGRATION("PQC Migration", "Algorithm classification catalog and PQC migration guidance", "/fxml/pqc_migration.fxml"),
    MIGRATION_PLANNER("Migration Planner", "Prioritized migration tasks, deadlines, and status tracking", "/fxml/migration_planner.fxml"),
    REPORTS("Reports", "Export assessment summaries and roadmaps to CSV and PDF", "/fxml/reports.fxml"),
    REFERENCE_CENTRE("Reference Centre", "Quantum threats, Shor/Grover explanations, and NIST PQC standards", "/fxml/reference.fxml"),
    SETTINGS("Settings", "Organization profile, scoring horizon, and database management", "/fxml/settings.fxml");

    private final String title;
    private final String subtitle;
    private final String fxmlPath;

    NavSection(String title, String subtitle, String fxmlPath) {
        this.title = title;
        this.subtitle = subtitle;
        this.fxmlPath = fxmlPath;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String getFxmlPath() {
        return fxmlPath;
    }
}
