package com.qshield.util;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Centralized application constants and configuration paths for QShield.
 */
public final class AppConfig {

    public static final String APP_TITLE = "QShield";
    public static final String APP_SUBTITLE = "Quantum-Aware Cybersecurity Risk Assessment & PQC Migration Planner";
    public static final String APP_VERSION = "1.0.0-SNAPSHOT";

    public static final double DEFAULT_WINDOW_WIDTH = 1280.0;
    public static final double DEFAULT_WINDOW_HEIGHT = 800.0;
    public static final double MIN_WINDOW_WIDTH = 1024.0;
    public static final double MIN_WINDOW_HEIGHT = 680.0;

    public static final String MAIN_FXML_PATH = "/fxml/main.fxml";
    public static final String DARK_THEME_CSS_PATH = "/css/qshield-dark.css";

    public static final String DATA_DIR_NAME = ".qshield";
    public static final String DATABASE_FILE_NAME = "qshield.db";

    public static final String ADVISORY_DISCLAIMER =
            "Educational & Defensive Assessment Tool: Risk scores model theoretical quantum exposure "
                    + "and business impact factors; they do not represent real-world attack probabilities or live vulnerability scans.";

    private AppConfig() {
        // Utility class; not meant to be instantiated.
    }

    /**
     * Resolves the persistent SQLite database path under the user's home directory
     * so application data survives restarts.
     *
     * @return absolute path to the SQLite database file
     */
    public static Path getDatabasePath() {
        String userHome = System.getProperty("user.home");
        return Paths.get(userHome, DATA_DIR_NAME, DATABASE_FILE_NAME);
    }
}
