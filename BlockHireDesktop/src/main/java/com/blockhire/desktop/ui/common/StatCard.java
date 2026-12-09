package com.blockhire.desktop.ui.common;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class StatCard extends VBox {

    private final Label valueLabel;

    public StatCard(String value, String caption, String accentColor) {
        this(null, value, caption, accentColor);
    }

    public StatCard(String icon, String value, String caption, String accentColor) {
        getStyleClass().add("stat-card");
        setSpacing(6);
        setPrefWidth(160);

        valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-card-value");
        valueLabel.setStyle("-fx-text-fill: " + accentColor + ";");

        Label captionLabel = new Label(caption);
        captionLabel.getStyleClass().add("stat-card-label");

        if (icon != null) {
            Label iconLabel = new Label(icon);
            iconLabel.getStyleClass().add("stat-card-icon");
            iconLabel.setStyle("-fx-text-fill: " + accentColor + ";");
            HBox topRow = new HBox(iconLabel);
            topRow.setAlignment(Pos.CENTER_LEFT);
            getChildren().addAll(topRow, valueLabel, captionLabel);
        } else {
            getChildren().addAll(valueLabel, captionLabel);
        }
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}