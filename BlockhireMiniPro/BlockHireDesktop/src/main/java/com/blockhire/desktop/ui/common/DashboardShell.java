package com.blockhire.desktop.ui.common;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

public class DashboardShell {

    private final BorderPane root = new BorderPane();
    private final StackPane contentArea = new StackPane();
    private final StackPane overlayHost = new StackPane();

    public DashboardShell(String appTitle, String screenTitle, String userDisplayName,
                          String role, List<NavItem> navItems, Runnable onLogout) {
        Sidebar sidebar = new Sidebar(appTitle, navItems, onLogout);
        HeaderBar header = new HeaderBar(screenTitle, userDisplayName, role);

        contentArea.setPadding(new Insets(22));
        contentArea.setStyle("-fx-background-color: #f4f6f9;");

        overlayHost.getChildren().add(contentArea);

        BorderPane centerWrapper = new BorderPane();
        centerWrapper.setTop(header);
        centerWrapper.setCenter(overlayHost);

        root.setLeft(sidebar);
        root.setCenter(centerWrapper);
    }

    public void setContent(Node node) {
        // Preserve any active loading overlay by only replacing the base
        // content layer (index 0), not the whole overlay stack.
        if (contentArea.getChildren().isEmpty()) {
            contentArea.getChildren().add(node);
        } else {
            contentArea.getChildren().set(0, node);
        }
    }

    /** Shows a translucent loading overlay above the current content, for
     *  screens doing a slower multi-step background fetch (e.g. the
     *  Company/Admin data aggregators). Purely additive — existing screens
     *  that never call this behave exactly as before. */
    public void showLoading(String message) {
        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setMaxSize(42, 42);
        Label label = new Label(message != null ? message : "Loading...");
        label.getStyleClass().add("loading-overlay-text");
        box.getChildren().addAll(spinner, label);

        StackPane overlay = new StackPane(box);
        overlay.getStyleClass().add("loading-overlay");
        overlay.setId("shell-loading-overlay");

        overlayHost.getChildren().removeIf(n -> "shell-loading-overlay".equals(n.getId()));
        overlayHost.getChildren().add(overlay);
    }

    public void hideLoading() {
        overlayHost.getChildren().removeIf(n -> "shell-loading-overlay".equals(n.getId()));
    }

    public Parent build() {
        return root;
    }

    public static Node placeholder(String sectionName) {
        return EmptyStateView.of("\u25A3", sectionName + " — coming soon",
                "This section is not yet available in this build.");
    }
}