package com.blockhire.desktop.ui.common;

import com.blockhire.desktop.model.EvaluationCreateRequest;
import com.blockhire.desktop.model.InterviewCreateRequest;
import com.blockhire.desktop.model.StudentDTO;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public final class FormDialogs {

    private FormDialogs() {
    }

    public static Optional<InterviewCreateRequest> showScheduleInterviewDialog(Long applicationId) {
        Dialog<InterviewCreateRequest> dialog = new Dialog<>();
        dialog.setTitle("Schedule Interview");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        DatePicker datePicker = new DatePicker();
        TextField timeField = new TextField();
        timeField.setPromptText("HH:mm, e.g. 14:30");
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("ONLINE", "OFFLINE", "TELEPHONIC");
        TextField interviewerField = new TextField();
        TextField locationField = new TextField();
        locationField.setPromptText("Meeting link or venue");
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #c0392b;");
        errorLabel.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        addRow(grid, 0, "Date", datePicker);
        addRow(grid, 1, "Time", timeField);
        addRow(grid, 2, "Type", typeBox);
        addRow(grid, 3, "Interviewer", interviewerField);
        addRow(grid, 4, "Location / Link", locationField);
        grid.add(errorLabel, 0, 5, 2, 1);

        dialog.getDialogPane().setContent(grid);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            errorLabel.setText("");
            if (datePicker.getValue() == null || timeField.getText().isBlank()
                    || typeBox.getValue() == null || interviewerField.getText().isBlank()) {
                errorLabel.setText("Date, time, type and interviewer are required.");
                event.consume();
                return;
            }
            try {
                LocalTime.parse(timeField.getText().trim(), DateTimeFormatter.ofPattern("HH:mm"));
            } catch (Exception ex) {
                errorLabel.setText("Time must be in HH:mm format, e.g. 14:30.");
                event.consume();
            }
        });

        dialog.setResultConverter(buttonType -> {
            if (buttonType != ButtonType.OK) {
                return null;
            }
            LocalTime time = LocalTime.parse(timeField.getText().trim(), DateTimeFormatter.ofPattern("HH:mm"));
            LocalDateTime dateTime = LocalDateTime.of(datePicker.getValue(), time);

            InterviewCreateRequest request = new InterviewCreateRequest();
            request.setApplicationId(applicationId);
            request.setInterviewDate(dateTime);
            request.setInterviewType(typeBox.getValue());
            request.setInterviewer(interviewerField.getText().trim());
            request.setLocation(locationField.getText());
            return request;
        });

        return dialog.showAndWait();
    }

    public static Optional<EvaluationCreateRequest> showEvaluationDialog(Long applicationId) {
        Dialog<EvaluationCreateRequest> dialog = new Dialog<>();
        dialog.setTitle("Evaluate Candidate");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField technicalField = new TextField();
        TextField communicationField = new TextField();
        TextField overallField = new TextField();
        TextArea remarksArea = new TextArea();
        remarksArea.setPrefRowCount(2);
        remarksArea.setWrapText(true);
        ComboBox<String> recommendationBox = new ComboBox<>();
        recommendationBox.getItems().addAll("STRONG_HIRE", "HIRE", "NO_HIRE", "STRONG_NO_HIRE");
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #c0392b;");
        errorLabel.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        addRow(grid, 0, "Technical Score (0-100)", technicalField);
        addRow(grid, 1, "Communication Score (0-100)", communicationField);
        addRow(grid, 2, "Overall Score (0-100)", overallField);
        addRow(grid, 3, "Remarks", remarksArea);
        addRow(grid, 4, "Recommendation", recommendationBox);
        grid.add(errorLabel, 0, 5, 2, 1);

        dialog.getDialogPane().setContent(grid);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            errorLabel.setText("");
            try {
                Double.parseDouble(technicalField.getText().trim());
                Double.parseDouble(communicationField.getText().trim());
                Double.parseDouble(overallField.getText().trim());
            } catch (NumberFormatException ex) {
                errorLabel.setText("All three scores must be valid numbers (0-100).");
                event.consume();
            }
        });

        dialog.setResultConverter(buttonType -> {
            if (buttonType != ButtonType.OK) {
                return null;
            }
            EvaluationCreateRequest request = new EvaluationCreateRequest();
            request.setApplicationId(applicationId);
            request.setTechnicalScore(Double.parseDouble(technicalField.getText().trim()));
            request.setCommunicationScore(Double.parseDouble(communicationField.getText().trim()));
            request.setOverallScore(Double.parseDouble(overallField.getText().trim()));
            request.setRemarks(remarksArea.getText());
            request.setRecommendation(recommendationBox.getValue());
            return request;
        });

        return dialog.showAndWait();
    }

    public static void showProfileDialog(StudentDTO student) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Student Profile");
        alert.setHeaderText(student.getFullName());

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));
        addInfoRow(grid, 0, "Email", student.getEmail());
        addInfoRow(grid, 1, "Roll Number", student.getRollNumber());
        addInfoRow(grid, 2, "Branch", student.getBranch());
        addInfoRow(grid, 3, "CGPA", student.getCgpa() != null ? String.valueOf(student.getCgpa()) : "Not set");
        addInfoRow(grid, 4, "Backlogs", String.valueOf(student.getBacklogs()));
        addInfoRow(grid, 5, "Phone", student.getPhone());
        addInfoRow(grid, 6, "Resume Status", student.getResumeStatus());
        addInfoRow(grid, 7, "Certificate Status", student.getCertificateStatus());

        alert.getDialogPane().setContent(grid);
        alert.showAndWait();
    }

    public static Optional<String> showStatusUpdateDialog(String currentStatus) {
        List<String> allStatuses = List.of("APPLIED", "SHORTLISTED", "INTERVIEW", "SELECTED",
                "REJECTED", "OFFERED", "HIRED");

        ChoiceDialog<String> dialog = new ChoiceDialog<>(currentStatus, allStatuses);
        dialog.setTitle("Update Application Status");
        dialog.setHeaderText("Current status: " + currentStatus);
        dialog.setContentText("New status:");

        return dialog.showAndWait();
    }

    private static void addRow(GridPane grid, int row, String label, javafx.scene.Node field) {
        Label l = new Label(label + ":");
        l.setStyle("-fx-font-weight: bold;");
        if (field instanceof TextField tf) {
            tf.setPrefWidth(260);
        }
        grid.add(l, 0, row);
        grid.add(field, 1, row);
    }

    private static void addInfoRow(GridPane grid, int row, String label, String value) {
        Label l = new Label(label + ":");
        l.setStyle("-fx-font-weight: bold;");
        Label v = new Label(value != null ? value : "Not set");
        grid.add(l, 0, row);
        grid.add(v, 1, row);
    }
}