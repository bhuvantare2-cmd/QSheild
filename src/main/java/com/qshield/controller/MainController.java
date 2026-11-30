package com.qshield.controller;

import com.qshield.model.NavSection;
import com.qshield.security.CryptoProviderInitializer;
import com.qshield.service.AppContext;
import com.qshield.util.AppConfig;
import com.qshield.util.ViewManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.util.EnumMap;
import java.util.Map;

/**
 * Root shell controller coordinating sidebar navigation, view routing,
 * and global status headers across all QShield modules.
 */
public class MainController {

    @FXML
    private Label headerTitleLabel;

    @FXML
    private Label headerSubtitleLabel;

    @FXML
    private Label disclaimerLabel;

    @FXML
    private Label orgSidebarLabel;

    @FXML
    private Label cryptoStatusSidebarLabel;

    @FXML
    private StackPane contentContainer;

    @FXML
    private Button navDashboardBtn;

    @FXML
    private Button navInventoryBtn;

    @FXML
    private Button navRiskBtn;

    @FXML
    private Button navPqcMigrationBtn;

    @FXML
    private Button navPlannerBtn;

    @FXML
    private Button navReportsBtn;

    @FXML
    private Button navReferenceBtn;

    @FXML
    private Button navSettingsBtn;

    private final Map<NavSection, Button> navButtonMap = new EnumMap<>(NavSection.class);
    private ViewManager viewManager;

    @FXML
    public void initialize() {
        // Initialize database + services on startup so all views share live SQLite state
        AppContext context = AppContext.getInstance();

        navButtonMap.put(NavSection.DASHBOARD, navDashboardBtn);
        navButtonMap.put(NavSection.ASSET_INVENTORY, navInventoryBtn);
        navButtonMap.put(NavSection.RISK_ASSESSMENT, navRiskBtn);
        navButtonMap.put(NavSection.PQC_MIGRATION, navPqcMigrationBtn);
        navButtonMap.put(NavSection.MIGRATION_PLANNER, navPlannerBtn);
        navButtonMap.put(NavSection.REPORTS, navReportsBtn);
        navButtonMap.put(NavSection.REFERENCE_CENTRE, navReferenceBtn);
        navButtonMap.put(NavSection.SETTINGS, navSettingsBtn);

        disclaimerLabel.setText(AppConfig.ADVISORY_DISCLAIMER);
        orgSidebarLabel.setText(context.getSettingsRepository().loadSettings().getOrganizationName());
        cryptoStatusSidebarLabel.setText("JCA: " + CryptoProviderInitializer.getBouncyCastleStatus());

        viewManager = new ViewManager(contentContainer);
        navigateTo(NavSection.DASHBOARD);
    }

    /**
     * Switches the active workspace section and updates header/sidebar state.
     *
     * @param section target section
     */
    public void navigateTo(NavSection section) {
        navButtonMap.values().forEach(btn -> btn.getStyleClass().remove("nav-button-active"));
        Button activeBtn = navButtonMap.get(section);
        if (activeBtn != null && !activeBtn.getStyleClass().contains("nav-button-active")) {
            activeBtn.getStyleClass().add("nav-button-active");
        }

        headerTitleLabel.setText(section.getTitle());
        headerSubtitleLabel.setText(section.getSubtitle());
        orgSidebarLabel.setText(AppContext.getInstance().getSettingsRepository().loadSettings().getOrganizationName());
        viewManager.showSection(section);
    }

    @FXML
    private void handleNavDashboard() {
        navigateTo(NavSection.DASHBOARD);
    }

    @FXML
    private void handleNavInventory() {
        navigateTo(NavSection.ASSET_INVENTORY);
    }

    @FXML
    private void handleNavRisk() {
        navigateTo(NavSection.RISK_ASSESSMENT);
    }

    @FXML
    private void handleNavPqcMigration() {
        navigateTo(NavSection.PQC_MIGRATION);
    }

    @FXML
    private void handleNavPlanner() {
        navigateTo(NavSection.MIGRATION_PLANNER);
    }

    @FXML
    private void handleNavReports() {
        navigateTo(NavSection.REPORTS);
    }

    @FXML
    private void handleNavReference() {
        navigateTo(NavSection.REFERENCE_CENTRE);
    }

    @FXML
    private void handleNavSettings() {
        navigateTo(NavSection.SETTINGS);
    }
}
