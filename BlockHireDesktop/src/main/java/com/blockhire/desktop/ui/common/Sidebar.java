package com.blockhire.desktop.ui.common;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Sidebar extends VBox {

    /**
     * Auto-maps known nav-item labels to an icon glyph, so every existing
     * dashboard's NavItem list (built with the old 2-arg constructor,
     * which leaves icon null) still gets a sensible icon without any of
     * those dashboard files needing to change. Screens can still override
     * this by using NavItem's 3-arg constructor with an explicit icon.
     */
    private static final Map<String, String> LABEL_ICONS = new HashMap<>();
    static {
        LABEL_ICONS.put("Dashboard", "\u25A3");
        LABEL_ICONS.put("My Profile", "\u1F464".isEmpty() ? "\u25CF" : "\u25CF"); // safe fallback glyph
        LABEL_ICONS.put("Company Profile", "\u25CF");
        LABEL_ICONS.put("Resume & Certificates", "\u2691");
        LABEL_ICONS.put("Job Opportunities", "\u2698");
        LABEL_ICONS.put("Job Drives", "\u2698");
        LABEL_ICONS.put("My Applications", "\u2637");
        LABEL_ICONS.put("Applications", "\u2637");
        LABEL_ICONS.put("Applicants", "\u2637");
        LABEL_ICONS.put("Interviews", "\u2637");
        LABEL_ICONS.put("Evaluations", "\u2713");
        LABEL_ICONS.put("Offers", "\u2726");
        LABEL_ICONS.put("Blockchain Verification", "\u26D3");
        LABEL_ICONS.put("Document Verification", "\u26D3");
        LABEL_ICONS.put("Blockchain Audit", "\u26D3");
        LABEL_ICONS.put("Students", "\u25CF");
        LABEL_ICONS.put("Manage Students", "\u25CF");
        LABEL_ICONS.put("Companies", "\u25A0");
        LABEL_ICONS.put("Manage Companies", "\u25A0");
        LABEL_ICONS.put("Manage Job Drives", "\u2698");
        LABEL_ICONS.put("Placements", "\u2726");
        LABEL_ICONS.put("Reports", "\u25A4");
    }

    public Sidebar(String appTitle, List<NavItem> items, Runnable onLogout) {
        setPrefWidth(230);
        setMinWidth(230);
        getStyleClass().add("sidebar");
        setPadding(new Insets(0));

        Label title = new Label(appTitle);
        title.getStyleClass().add("sidebar-title");

        Label subtitle = new Label("PLACEMENT MANAGEMENT");
        subtitle.getStyleClass().add("sidebar-subtitle");

        VBox titleBox = new VBox(2, title, subtitle);
        titleBox.setPadding(new Insets(26, 22, 24, 22));

        VBox navBox = new VBox();
        java.util.List<Button> allButtons = new java.util.ArrayList<>();

        for (NavItem item : items) {
            Button button = buildButton(item, allButtons);
            navBox.getChildren().add(button);
            allButtons.add(button);
        }
        // Highlight the first item (Dashboard) as active on initial load.
        if (!allButtons.isEmpty()) {
            allButtons.get(0).getStyleClass().add("sidebar-button-active");
        }

        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutButton = new Button("\u2716   Logout");
        logoutButton.getStyleClass().add("sidebar-logout-button");
        logoutButton.setMaxWidth(Double.MAX_VALUE);
        logoutButton.setOnAction(e -> onLogout.run());

        getChildren().addAll(titleBox, navBox, spacer, logoutButton);
    }

    private Button buildButton(NavItem item, List<Button> siblings) {
        String icon = item.getIcon() != null ? item.getIcon() : LABEL_ICONS.getOrDefault(item.getLabel(), "\u25CF");

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 13px;");
        Label textLabel = new Label(item.getLabel());

        HBox content = new HBox(12, iconLabel, textLabel);
        content.setAlignment(Pos.CENTER_LEFT);

        Button button = new Button();
        button.setGraphic(content);
        button.getStyleClass().add("sidebar-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);

        button.setOnAction(e -> {
            for (Button sibling : siblings) {
                sibling.getStyleClass().remove("sidebar-button-active");
            }
            button.getStyleClass().add("sidebar-button-active");
            item.getAction().run();
        });

        return button;
    }
}