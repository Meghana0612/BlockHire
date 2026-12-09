package com.blockhire.desktop.ui.common;

import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

import java.util.Map;

/**
 * Drop-in badge renderer for any status-style TableView column.
 *
 * Usage (in any existing screen, entirely optional — tables that don't
 * adopt this keep working exactly as before with plain text cells):
 *
 *   TableColumn<JobApplicationDTO, String> statusCol = new TableColumn<>("Status");
 *   statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
 *   statusCol.setCellFactory(StatusBadge.cellFactory());
 */
public final class StatusBadge {

    private static final Map<String, String> STYLE_BY_VALUE = Map.ofEntries(
            Map.entry("APPLIED", "badge-neutral"),
            Map.entry("UPCOMING", "badge-neutral"),
            Map.entry("SHORTLISTED", "badge-info"),
            Map.entry("SCHEDULED", "badge-info"),
            Map.entry("ACTIVE", "badge-success"),
            Map.entry("INTERVIEW", "badge-info"),
            Map.entry("SELECTED", "badge-success"),
            Map.entry("OFFERED", "badge-success"),
            Map.entry("HIRED", "badge-success"),
            Map.entry("ACCEPTED", "badge-success"),
            Map.entry("VERIFIED", "badge-success"),
            Map.entry("BLOCKCHAIN_VERIFIED", "badge-success"),
            Map.entry("COMPLETED", "badge-success"),
            Map.entry("UPLOADED", "badge-warning"),
            Map.entry("GENERATED", "badge-warning"),
            Map.entry("PENDING", "badge-warning"),
            Map.entry("NOT_UPLOADED", "badge-danger"),
            Map.entry("REJECTED", "badge-danger"),
            Map.entry("CANCELLED", "badge-danger"),
            Map.entry("CLOSED", "badge-danger")
    );

    private StatusBadge() {
    }

    public static <T> Callback<TableColumn<T, String>, TableCell<T, String>> cellFactory() {
        return column -> new TableCell<>() {
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setGraphic(null);
                    return;
                }
                setGraphic(create(value));
            }
        };
    }

    public static Label create(String statusText) {
        Label badge = new Label(statusText);
        String styleClass = STYLE_BY_VALUE.getOrDefault(statusText == null ? "" : statusText.toUpperCase(), "badge-neutral");
        badge.getStyleClass().addAll("badge", styleClass);
        return badge;
    }
}