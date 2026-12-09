package com.blockhire.desktop.ui.company;

import com.blockhire.desktop.model.CompanyCreateRequest;
import com.blockhire.desktop.model.CompanyDTO;
import com.blockhire.desktop.model.CompanyUpdateRequest;
import com.blockhire.desktop.service.CompanyService;
import com.blockhire.desktop.session.SessionManager;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class CompanyProfileView {

    private final CompanyService companyService = new CompanyService();
    private final Long userId;
    private final Runnable onSaved;
    private final VBox root = new VBox(16);

    public CompanyProfileView(Long userId, Runnable onSaved) {
        this.userId = userId;
        this.onSaved = onSaved;
    }

    public Node build() {
        Long existingProfileId = SessionManager.getCurrentUser().getProfileId();

        if (existingProfileId == null) {
            root.getChildren().setAll(buildForm(null));
        } else {
            root.getChildren().setAll(new Label("Loading profile..."));
            UiUtils.runAsync(
                    () -> companyService.getById(existingProfileId),
                    company -> javafx.application.Platform.runLater(() -> root.getChildren().setAll(buildForm(company))),
                    error -> root.getChildren().setAll(new Label("Failed to load profile: " + error.getMessage()))
            );
        }

        return root;
    }

    private Node buildForm(CompanyDTO existing) {
        boolean isEdit = existing != null;

        Label heading = new Label(isEdit ? "Edit Company Profile" : "Create Company Profile");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        TextField nameField = new TextField(isEdit ? existing.getCompanyName() : "");
        TextField industryField = new TextField(isEdit ? nullSafe(existing.getIndustry()) : "");
        TextField locationField = new TextField(isEdit ? nullSafe(existing.getLocation()) : "");
        TextField websiteField = new TextField(isEdit ? nullSafe(existing.getWebsite()) : "");
        TextArea descriptionArea = new TextArea(isEdit ? nullSafe(existing.getDescription()) : "");
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setWrapText(true);

        Label statusLabel = new Label();
        statusLabel.setWrapText(true);

        Button saveButton = new Button(isEdit ? "Save Changes" : "Create Profile");
        saveButton.setStyle("-fx-background-color: #1a2340; -fx-text-fill: white; -fx-padding: 8 20;");

        saveButton.setOnAction(e -> {
            if (nameField.getText().isBlank()) {
                statusLabel.setStyle("-fx-text-fill: #c0392b;");
                statusLabel.setText("Company name is required.");
                return;
            }

            saveButton.setDisable(true);
            statusLabel.setText("");

            if (isEdit) {
                CompanyUpdateRequest request = new CompanyUpdateRequest();
                request.setCompanyName(nameField.getText().trim());
                request.setIndustry(blankToNull(industryField.getText()));
                request.setLocation(blankToNull(locationField.getText()));
                request.setWebsite(blankToNull(websiteField.getText()));
                request.setDescription(blankToNull(descriptionArea.getText()));

                UiUtils.runAsync(
                        () -> companyService.update(existing.getId(), request),
                        updated -> onSaveSuccess(saveButton, statusLabel, "Profile updated successfully."),
                        error -> onSaveError(saveButton, statusLabel, error.getMessage())
                );
            } else {
                CompanyCreateRequest request = new CompanyCreateRequest();
                request.setUserId(userId);
                request.setCompanyName(nameField.getText().trim());
                request.setIndustry(blankToNull(industryField.getText()));
                request.setLocation(blankToNull(locationField.getText()));
                request.setWebsite(blankToNull(websiteField.getText()));
                request.setDescription(blankToNull(descriptionArea.getText()));

                UiUtils.runAsync(
                        () -> companyService.create(request),
                        created -> {
                            // Update the cached session so every other screen
                            // (Job Drives, Applicants, etc.) immediately has the
                            // right companyId without requiring a re-login.
                            SessionManager.getCurrentUser().setProfileId(created.getId());
                            onSaveSuccess(saveButton, statusLabel, "Company profile created successfully.");
                        },
                        error -> onSaveError(saveButton, statusLabel, error.getMessage())
                );
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);
        grid.setPadding(new Insets(10, 0, 10, 0));
        addFormRow(grid, 0, "Company Name", nameField);
        addFormRow(grid, 1, "Industry", industryField);
        addFormRow(grid, 2, "Location", locationField);
        addFormRow(grid, 3, "Website", websiteField);
        addFormRow(grid, 4, "Description", descriptionArea);

        VBox box = new VBox(16, heading, grid, saveButton, statusLabel);
        return box;
    }

    private void onSaveSuccess(Button saveButton, Label statusLabel, String message) {
        javafx.application.Platform.runLater(() -> {
            saveButton.setDisable(false);
            statusLabel.setStyle("-fx-text-fill: #2e7d32;");
            statusLabel.setText(message);
            if (onSaved != null) {
                onSaved.run();
            }
        });
    }

    private void onSaveError(Button saveButton, Label statusLabel, String message) {
        javafx.application.Platform.runLater(() -> {
            saveButton.setDisable(false);
            statusLabel.setStyle("-fx-text-fill: #c0392b;");
            statusLabel.setText(message);
        });
    }

    private void addFormRow(GridPane grid, int row, String label, Node field) {
        Label l = new Label(label + ":");
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #555555;");
        if (field instanceof TextField tf) {
            tf.setPrefWidth(320);
        }
        grid.add(l, 0, row);
        grid.add(field, 1, row);
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}