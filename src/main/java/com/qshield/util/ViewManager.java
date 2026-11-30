package com.qshield.util;

import com.qshield.controller.RefreshableView;
import com.qshield.model.NavSection;
import javafx.animation.FadeTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Loads, caches, and transitions between QShield's eight JavaFX section views.
 */
public class ViewManager {

    private final StackPane container;
    private final Map<NavSection, Node> viewCache = new EnumMap<>(NavSection.class);
    private final Map<NavSection, Object> controllerCache = new EnumMap<>(NavSection.class);

    public ViewManager(StackPane container) {
        this.container = container;
    }

    /**
     * Displays the requested section, caching its FXML node and invoking
     * {@link RefreshableView#onViewActivated()} if supported by its controller.
     */
    public void showSection(NavSection section) {
        Node view = viewCache.get(section);
        Object controller = controllerCache.get(section);

        if (view == null) {
            try {
                URL url = Objects.requireNonNull(
                        getClass().getResource(section.getFxmlPath()),
                        "Missing FXML view: " + section.getFxmlPath()
                );
                FXMLLoader loader = new FXMLLoader(url);
                view = loader.load();
                controller = loader.getController();
                viewCache.put(section, view);
                if (controller != null) {
                    controllerCache.put(section, controller);
                }
            } catch (IOException e) {
                throw new IllegalStateException("Failed to load view for " + section, e);
            }
        }

        if (controller instanceof RefreshableView refreshable) {
            refreshable.onViewActivated();
        }

        view.setOpacity(0.0);
        container.getChildren().setAll(view);

        FadeTransition fade = new FadeTransition(Duration.millis(170), view);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();
    }
}
