package com.blockhire.desktop.ui.common;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class UiUtils {

    private UiUtils() {
    }

    /** Runs backgroundWork off the JavaFX thread, then hands the result (or error) back on it. */
    public static <T> void runAsync(Supplier<T> backgroundWork, Consumer<T> onSuccess, Consumer<Throwable> onError) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() {
                return backgroundWork.get();
            }
        };
        task.setOnSucceeded(e -> onSuccess.accept(task.getValue()));
        task.setOnFailed(e -> onError.accept(task.getException()));
        Thread thread = new Thread(task, "blockhire-api-call");
        thread.setDaemon(true);
        thread.start();
    }

    public static void showError(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR, message);
            alert.setHeaderText("Something went wrong");
            styleDialog(alert);
            alert.showAndWait();
        });
    }

    public static void showInfo(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
            alert.setHeaderText("Success");
            styleDialog(alert);
            alert.showAndWait();
        });
    }

    public static void showConfirm(String message, Runnable onConfirm) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message);
            alert.setHeaderText("Please confirm");
            styleDialog(alert);
            alert.showAndWait().ifPresent(response -> {
                if (response.getButtonData().isDefaultButton()) {
                    onConfirm.run();
                }
            });
        });
    }

    private static void styleDialog(Alert alert) {
        try {
            String css = UiUtils.class.getResource("/css/theme.css").toExternalForm();
            alert.getDialogPane().getStylesheets().add(css);
        } catch (Exception ignored) {
            // If the stylesheet can't be found for any reason, the dialog
            // still functions with default styling — never block on this.
        }
    }
}