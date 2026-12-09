package com.blockhire.desktop.ui.student;

import com.blockhire.desktop.model.StudentDTO;
import com.blockhire.desktop.model.StudentUpdateRequest;
import com.blockhire.desktop.service.StudentService;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class StudentProfileView {

    private final StudentService studentService = new StudentService();
    private final Long studentId;
    private final Runnable onSaved;
    private final VBox root = new VBox(16);

    public StudentProfileView(Long studentId, Runnable onSaved) {
        this.studentId = studentId;
        this.onSaved = onSaved;
    }

    public Node build() {
        root.getChildren().setAll(new Label("Loading profile..."));
        UiUtils.runAsync(
                () -> studentService.getById(studentId),
                this::renderForm,
                error -> root.getChildren().setAll(new Label("Failed to load profile: " + error.getMessage()))
        );
        return root;
    }

    private void renderForm(StudentDTO student) {
        javafx.application.Platform.runLater(() -> {
            Label heading = new Label("Edit Profile");
            heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

            TextField rollNumberField = new TextField(nullSafe(student.getRollNumber()));
            TextField branchField = new TextField(nullSafe(student.getBranch()));
            TextField cgpaField = new TextField(student.getCgpa() != null ? String.valueOf(student.getCgpa()) : "");
            TextField backlogsField = new TextField(String.valueOf(student.getBacklogs()));
            TextField phoneField = new TextField(nullSafe(student.getPhone()));
            TextField walletField = new TextField(nullSafe(student.getWalletAddress()));
            walletField.setPromptText("0x... (optional, needed for future blockchain features)");

            Label statusLabel = new Label();
            statusLabel.setWrapText(true);

            Button saveButton = new Button("Save Changes");
            saveButton.setStyle("-fx-background-color: #1a2340; -fx-text-fill: white; -fx-padding: 8 20;");
            saveButton.setOnAction(e -> save(rollNumberField, branchField, cgpaField, backlogsField,
                    phoneField, walletField, statusLabel, saveButton));

            GridPane grid = new GridPane();
            grid.setHgap(14);
            grid.setVgap(12);
            grid.setPadding(new Insets(10, 0, 10, 0));
            addFormRow(grid, 0, "Roll Number", rollNumberField);
            addFormRow(grid, 1, "Branch", branchField);
            addFormRow(grid, 2, "CGPA", cgpaField);
            addFormRow(grid, 3, "Backlogs", backlogsField);
            addFormRow(grid, 4, "Phone", phoneField);
            addFormRow(grid, 5, "Wallet Address", walletField);

            root.getChildren().setAll(heading, grid, saveButton, statusLabel);
        });
    }

    private void save(TextField rollNumberField, TextField branchField, TextField cgpaField,
                      TextField backlogsField, TextField phoneField, TextField walletField,
                      Label statusLabel, Button saveButton) {
        statusLabel.setStyle("-fx-text-fill: #c0392b;");
        statusLabel.setText("");

        double cgpa;
        int backlogs;
        try {
            cgpa = Double.parseDouble(cgpaField.getText().trim());
            backlogs = Integer.parseInt(backlogsField.getText().trim());
        } catch (NumberFormatException ex) {
            statusLabel.setText("CGPA and Backlogs must be valid numbers.");
            return;
        }

        if (rollNumberField.getText().isBlank() || branchField.getText().isBlank()) {
            statusLabel.setText("Roll number and branch are required.");
            return;
        }

        StudentUpdateRequest request = new StudentUpdateRequest();
        request.setRollNumber(rollNumberField.getText().trim());
        request.setBranch(branchField.getText().trim());
        request.setCgpa(cgpa);
        request.setBacklogs(backlogs);
        request.setPhone(phoneField.getText().isBlank() ? null : phoneField.getText().trim());
        request.setWalletAddress(walletField.getText().isBlank() ? null : walletField.getText().trim());

        saveButton.setDisable(true);
        UiUtils.runAsync(
                () -> studentService.updateProfile(studentId, request),
                updated -> {
                    saveButton.setDisable(false);
                    statusLabel.setStyle("-fx-text-fill: #2e7d32;");
                    statusLabel.setText("Profile updated successfully.");
                    if (onSaved != null) {
                        onSaved.run();
                    }
                },
                error -> {
                    saveButton.setDisable(false);
                    statusLabel.setStyle("-fx-text-fill: #c0392b;");
                    statusLabel.setText(error.getMessage());
                }
        );
    }

    private void addFormRow(GridPane grid, int row, String label, TextField field) {
        Label l = new Label(label + ":");
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #555555;");
        field.setPrefWidth(280);
        grid.add(l, 0, row);
        grid.add(field, 1, row);
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }
}