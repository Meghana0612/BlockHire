package com.blockhire.desktop.ui.common;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Drop-in empty-state placeholder for any list/table that has no data.
 * Usage (optional — existing screens that show a plain "no data" Label
 * keep working; this is a nicer replacement for that pattern):
 *
 *   if (rows.isEmpty()) {
 *       container.getChildren().setAll(EmptyStateView.of("\u2637",
 *           "No applications yet", "Applications will appear here once students apply."));
 *   }
 */
public final class EmptyStateView {

    private EmptyStateView() {
    }

    public static Node of(String icon, String title, String subtitle) {
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("empty-state-icon");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("section-heading");

        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("empty-state-text");
        subtitleLabel.setWrapText(true);
        subtitleLabel.setMaxWidth(360);

        VBox box = new VBox(8, iconLabel, titleLabel, subtitleLabel);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("empty-state");
        return box;
    }
}