package com.blockhire.desktop.ui.common;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class HeaderBar extends HBox {

    public HeaderBar(String screenTitle, String userDisplayName, String role) {
        setPadding(new Insets(14, 26, 14, 26));
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(16);
        getStyleClass().add("header-bar");

        Label titleLabel = new Label(screenTitle);
        titleLabel.getStyleClass().add("header-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane avatar = buildAvatar(userDisplayName);

        Label nameLabel = new Label(userDisplayName);
        nameLabel.getStyleClass().add("header-user-name");

        Label roleBadge = new Label(role);
        roleBadge.getStyleClass().addAll("role-badge", roleBadgeStyleClass(role));

        VBox userInfo = new VBox(3, nameLabel, roleBadge);
        userInfo.setAlignment(Pos.CENTER_RIGHT);

        HBox userBlock = new HBox(10, userInfo, avatar);
        userBlock.setAlignment(Pos.CENTER_RIGHT);

        getChildren().addAll(titleLabel, spacer, userBlock);
    }

    private StackPane buildAvatar(String userDisplayName) {
        String initials = computeInitials(userDisplayName);

        Region circle = new Region();
        circle.getStyleClass().add("avatar-circle");
        circle.setPrefSize(36, 36);
        circle.setMinSize(36, 36);
        circle.setMaxSize(36, 36);

        Label initialsLabel = new Label(initials);
        initialsLabel.getStyleClass().add("avatar-circle-label");

        StackPane pane = new StackPane(circle, initialsLabel);
        return pane;
    }

    private String computeInitials(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "?";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    private String roleBadgeStyleClass(String role) {
        if (role == null) {
            return "role-badge-student";
        }
        return switch (role) {
            case "ADMIN" -> "role-badge-admin";
            case "COMPANY" -> "role-badge-company";
            default -> "role-badge-student";
        };
    }
}