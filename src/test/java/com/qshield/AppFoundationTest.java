package com.qshield;

import com.qshield.security.CryptoProviderInitializer;
import com.qshield.util.AppConfig;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 1 smoke tests verifying project configuration, resource availability,
 * and JCA/Bouncy Castle provider initialization.
 */
class AppFoundationTest {

    @Test
    void appConfigProvidesValidMetadataAndDatabasePath() {
        assertFalse(AppConfig.APP_TITLE.isBlank());
        assertFalse(AppConfig.ADVISORY_DISCLAIMER.isBlank());

        Path dbPath = AppConfig.getDatabasePath();
        assertNotNull(dbPath);
        assertTrue(dbPath.toString().endsWith(AppConfig.DATABASE_FILE_NAME));
    }

    @Test
    void fxmlAndStylesheetResourcesExistOnClasspath() {
        assertNotNull(getClass().getResource(AppConfig.MAIN_FXML_PATH),
                "main.fxml must be present on classpath");
        assertNotNull(getClass().getResource(AppConfig.DARK_THEME_CSS_PATH),
                "qshield-dark.css must be present on classpath");
    }

    @Test
    void bouncyCastleProviderInitializesSuccessfully() {
        boolean available = CryptoProviderInitializer.ensureInitialized();
        assertTrue(available, "Bouncy Castle JCA provider should be registered");
        assertTrue(CryptoProviderInitializer.isBouncyCastleAvailable());
        assertTrue(CryptoProviderInitializer.getBouncyCastleStatus().startsWith("BC"));
    }
}
