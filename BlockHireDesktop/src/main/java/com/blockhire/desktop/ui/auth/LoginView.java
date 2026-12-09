package com.blockhire.desktop.ui.auth;

import com.blockhire.desktop.MainApp;
import com.blockhire.desktop.model.AuthResponse;
import com.blockhire.desktop.model.LoginRequest;
import com.blockhire.desktop.service.AuthService;
import com.blockhire.desktop.session.SessionManager;
import com.blockhire.desktop.ui.admin.AdminDashboardView;
import com.blockhire.desktop.ui.common.UiUtils;
import com.blockhire.desktop.ui.company.CompanyDashboardView;
import com.blockhire.desktop.ui.student.StudentDashboardView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class LoginView {

    private final AuthService authService = new AuthService();
    private Label statusLabel;
    private ProgressIndicator progressIndicator;

    public Parent build() {
        Label logo = new Label("BlockHire");
        logo.getStyleClass().add("auth-logo");

        Label tagline = new Label("Blockchain-Verified University Placement Management");
        tagline.getStyleClass().add("auth-tagline");

        Label formHeading = new Label("Sign in to your account");
        formHeading.getStyleClass().add("section-heading");

        Label emailLabel = new Label("Email");
        emailLabel.getStyleClass().add("field-label");
        TextField emailField = new TextField();
        emailField.setPromptText("you@university.edu");
        emailField.setPrefWidth(340);

        Label passwordLabel = new Label("Password");
        passwordLabel.getStyleClass().add("field-label");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");

        Button loginButton = new Button("Sign In");
        loginButton.getStyleClass().add("primary-button");
        loginButton.setMaxWidth(Double.MAX_VALUE);

        progressIndicator = new ProgressIndicator();
        progressIndicator.setMaxSize(18, 18);
        progressIndicator.setVisible(false);
        progressIndicator.setManaged(false);

        Hyperlink registerLink = new Hyperlink("New here? Create an account");
        registerLink.getStyleClass().add("link-button");
        registerLink.setOnAction(e -> MainApp.setRoot(new RegisterView().build()));

        statusLabel = new Label();
        statusLabel.getStyleClass().add("error-text");
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(340);

        loginButton.setOnAction(e -> doLogin(emailField.getText(), passwordField.getText(), loginButton));
        passwordField.setOnAction(e -> doLogin(emailField.getText(), passwordField.getText(), loginButton));

        VBox formFields = new VBox(4, emailLabel, emailField, passwordLabel, passwordField);
        formFields.setSpacing(6);

        VBox card = new VBox(16,
                logo, tagline, new Separator(),
                formHeading, formFields, loginButton, progressIndicator,
                statusLabel, registerLink);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(430);

        VBox centered = new VBox(card);
        centered.setAlignment(Pos.CENTER);

        StackPane root = new StackPane(centered);
        root.getStyleClass().add("auth-background");
        root.setPadding(new Insets(20));
        return root;
    }

    private void doLogin(String email, String password, Button loginButton) {
        statusLabel.setText("");

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            statusLabel.setText("Please enter both email and password.");
            return;
        }

        setBusy(true, loginButton);
        UiUtils.runAsync(
                () -> authService.login(new LoginRequest(email.trim(), password)),
                authResponse -> {
                    setBusy(false, loginButton);
                    SessionManager.setCurrentUser(authResponse);
                    routeToDashboard(authResponse);
                },
                error -> {
                    setBusy(false, loginButton);
                    statusLabel.setText(error.getMessage());
                }
        );
    }

    private void setBusy(boolean busy, Button loginButton) {
        javafx.application.Platform.runLater(() -> {
            loginButton.setDisable(busy);
            progressIndicator.setVisible(busy);
            progressIndicator.setManaged(busy);
        });
    }

    private void routeToDashboard(AuthResponse user) {
        javafx.application.Platform.runLater(() -> {
            switch (user.getRole()) {
                case "STUDENT" -> MainApp.setRoot(new StudentDashboardView().build());
                case "COMPANY" -> MainApp.setRoot(new CompanyDashboardView().build());
                case "ADMIN" -> MainApp.setRoot(new AdminDashboardView().build());
                default -> statusLabel.setText("Unknown role: " + user.getRole());
            }
        });
    }
}