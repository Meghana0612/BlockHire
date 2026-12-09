package com.blockhire.desktop.ui.auth;

import com.blockhire.desktop.MainApp;
import com.blockhire.desktop.model.RegisterRequest;
import com.blockhire.desktop.service.AuthService;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.regex.Pattern;

public class RegisterView {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final AuthService authService = new AuthService();
    private Label statusLabel;
    private ProgressIndicator progressIndicator;

    public Parent build() {
        Label logo = new Label("BlockHire");
        logo.getStyleClass().add("auth-logo");

        Label formHeading = new Label("Create your account");
        formHeading.getStyleClass().add("section-heading");

        TextField fullNameField = labeledField("Full Name", "e.g. Ananya Sharma");
        TextField emailField = labeledField("Email", "you@university.edu");

        Label passwordLabel = new Label("Password");
        passwordLabel.getStyleClass().add("field-label");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("At least 6 characters");

        Label confirmLabel = new Label("Confirm Password");
        confirmLabel.getStyleClass().add("field-label");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Re-enter your password");

        Label roleLabel = new Label("I am registering as");
        roleLabel.getStyleClass().add("field-label");
        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("STUDENT", "COMPANY", "ADMIN");
        roleBox.setPromptText("Select role");
        roleBox.setMaxWidth(Double.MAX_VALUE);

        Button registerButton = new Button("Create Account");
        registerButton.getStyleClass().add("primary-button");
        registerButton.setMaxWidth(Double.MAX_VALUE);

        progressIndicator = new ProgressIndicator();
        progressIndicator.setMaxSize(18, 18);
        progressIndicator.setVisible(false);
        progressIndicator.setManaged(false);

        Hyperlink backToLogin = new Hyperlink("Already have an account? Sign in");
        backToLogin.getStyleClass().add("link-button");
        backToLogin.setOnAction(e -> MainApp.setRoot(new LoginView().build()));

        statusLabel = new Label();
        statusLabel.getStyleClass().add("error-text");
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(360);

        registerButton.setOnAction(e -> doRegister(
                fullNameField.getText(), emailField.getText(), passwordField.getText(),
                confirmPasswordField.getText(), roleBox.getValue(), registerButton));

        VBox nameBlock = fieldBlock("Full Name", fullNameField);
        VBox emailBlock = fieldBlock("Email", emailField);
        VBox passwordBlock = new VBox(4, passwordLabel, passwordField);
        VBox confirmBlock = new VBox(4, confirmLabel, confirmPasswordField);
        VBox roleBlock = new VBox(4, roleLabel, roleBox);

        VBox card = new VBox(14,
                logo, formHeading, new Separator(),
                nameBlock, emailBlock, passwordBlock, confirmBlock, roleBlock,
                registerButton, progressIndicator, statusLabel, backToLogin);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(440);

        VBox centered = new VBox(card);
        centered.setAlignment(Pos.CENTER);
        centered.setPadding(new Insets(30, 0, 30, 0));

        ScrollPane scrollPane = new ScrollPane(centered);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("scroll-pane");
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        StackPane root = new StackPane(scrollPane);
        root.getStyleClass().add("auth-background");
        return root;
    }

    private TextField labeledField(String label, String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        return field;
    }

    private VBox fieldBlock(String label, TextField field) {
        Label l = new Label(label);
        l.getStyleClass().add("field-label");
        return new VBox(4, l, field);
    }

    private void doRegister(String fullName, String email, String password,
                            String confirmPassword, String role, Button registerButton) {
        statusLabel.setText("");

        // Client-side validation gives immediate feedback before ever
        // hitting the network; the backend's own validation (Phase 3)
        // remains the actual source of truth and still runs regardless.
        if (fullName == null || fullName.isBlank()) {
            statusLabel.setText("Full name is required.");
            return;
        }
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            statusLabel.setText("Please enter a valid email address.");
            return;
        }
        if (password == null || password.length() < 6) {
            statusLabel.setText("Password must be at least 6 characters long.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            statusLabel.setText("Passwords do not match.");
            return;
        }
        if (role == null) {
            statusLabel.setText("Please select a role.");
            return;
        }

        setBusy(true, registerButton);
        RegisterRequest request = new RegisterRequest(fullName.trim(), email.trim(), password, confirmPassword, role);

        UiUtils.runAsync(
                () -> authService.register(request),
                authResponse -> {
                    setBusy(false, registerButton);
                    UiUtils.showInfo("Account created successfully. Please sign in.");
                    javafx.application.Platform.runLater(() -> MainApp.setRoot(new LoginView().build()));
                },
                error -> {
                    setBusy(false, registerButton);
                    statusLabel.setText(error.getMessage());
                }
        );
    }

    private void setBusy(boolean busy, Button registerButton) {
        javafx.application.Platform.runLater(() -> {
            registerButton.setDisable(busy);
            progressIndicator.setVisible(busy);
            progressIndicator.setManaged(busy);
        });
    }
}