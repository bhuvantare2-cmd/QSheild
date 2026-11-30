package com.qshield;

import com.qshield.security.CryptoProviderInitializer;
import com.qshield.util.AppConfig;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

/**
 * Primary JavaFX {@link Application} class for QShield.
 *
 * <p>Initializes the cryptographic provider environment, loads the root
 * shell layout from FXML, applies the dark cybersecurity stylesheet,
 * and presents the primary desktop window.</p>
 */
public class QShieldApp extends Application {

    /**
     * Convenience helper invoked by {@link Main#main(String[])}.
     *
     * @param args command-line arguments
     */
    public static void launchApp(String[] args) {
        launch(args);
    }

    @Override
    public void init() {
        // Register Bouncy Castle JCA provider early so all layers can inspect capabilities.
        CryptoProviderInitializer.ensureInitialized();
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        URL fxmlUrl = Objects.requireNonNull(
                getClass().getResource(AppConfig.MAIN_FXML_PATH),
                "Missing FXML resource: " + AppConfig.MAIN_FXML_PATH
        );
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        Scene scene = new Scene(root, AppConfig.DEFAULT_WINDOW_WIDTH, AppConfig.DEFAULT_WINDOW_HEIGHT);
        URL cssUrl = Objects.requireNonNull(
                getClass().getResource(AppConfig.DARK_THEME_CSS_PATH),
                "Missing CSS resource: " + AppConfig.DARK_THEME_CSS_PATH
        );
        scene.getStylesheets().add(cssUrl.toExternalForm());

        primaryStage.setTitle(AppConfig.APP_TITLE + " — " + AppConfig.APP_SUBTITLE);
        primaryStage.setMinWidth(AppConfig.MIN_WINDOW_WIDTH);
        primaryStage.setMinHeight(AppConfig.MIN_WINDOW_HEIGHT);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Direct JavaFX entry point used by {@code mvn javafx:run}.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
