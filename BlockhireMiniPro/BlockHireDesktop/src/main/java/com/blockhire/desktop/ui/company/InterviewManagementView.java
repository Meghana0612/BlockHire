package com.blockhire.desktop.ui.company;

import com.blockhire.desktop.model.InterviewCreateRequest;
import com.blockhire.desktop.model.JobApplicationDTO;
import com.blockhire.desktop.model.JobDriveDTO;
import com.blockhire.desktop.service.ApplicationService;
import com.blockhire.desktop.service.CompanyDataAggregator;
import com.blockhire.desktop.service.InterviewService;
import com.blockhire.desktop.service.JobDriveService;
import com.blockhire.desktop.ui.common.UiUtils;
import com.blockhire.desktop.ui.company.model.InterviewRow;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class InterviewManagementView {

    private final JobDriveService jobDriveService = new JobDriveService();
    private final ApplicationService applicationService = new ApplicationService();
    private final InterviewService interviewService = new InterviewService();
    private final CompanyDataAggregator aggregator = new CompanyDataAggregator();

    private final Long companyId;
    private final VBox root = new VBox(20);
    private ComboBox<JobApplicationDTO> applicationBox;
    private TableView<InterviewRow> allInterviewsTable;

    public InterviewManagementView(Long companyId) {
        this.companyId = companyId;
    }

    public Node build() {
        Label heading = new Label("Interviews");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        VBox formSection = buildScheduleForm();
        buildAllInterviewsTable();

        Label allHeading = new Label("All Scheduled Interviews");
        allHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        root.getChildren().setAll(heading, formSection, allHeading, allInterviewsTable);

        if (companyId != null) {
            loadAllInterviews();
        }

        return root;
    }

    private VBox buildScheduleForm() {
        Label formHeading = new Label("Schedule a New Interview");
        formHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        ComboBox<JobDriveDTO> driveBox = new ComboBox<>();
        driveBox.setPromptText("Select a job drive");
        driveBox.setMaxWidth(500);
        driveBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(JobDriveDTO drive) {
                return drive == null ? "" : drive.getJobRole() + " (" + drive.getDriveStatus() + ")";
            }

            @Override
            public JobDriveDTO fromString(String string) { return null; }
        });

        applicationBox = new ComboBox<>();
        applicationBox.setPromptText("Select a candidate");
        applicationBox.setMaxWidth(500);
        applicationBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(JobApplicationDTO app) {
                return app == null ? "" : app.getStudentName() + " (" + app.getRollNumber() + ") — " + app.getStatus();
            }

            @Override
            public JobApplicationDTO fromString(String string) { return null; }
        });

        DatePicker datePicker = new DatePicker();
        TextField timeField = new TextField();
        timeField.setPromptText("HH:mm, e.g. 14:30");
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("ONLINE", "OFFLINE", "TELEPHONIC");
        TextField interviewerField = new TextField();
        TextField locationField = new TextField();
        locationField.setPromptText("Meeting link or venue");

        Label statusLabel = new Label();
        statusLabel.setWrapText(true);

        Button scheduleButton = new Button("Schedule Interview");
        scheduleButton.setStyle("-fx-background-color: #1a2340; -fx-text-fill: white; -fx-padding: 8 20;");
        scheduleButton.setOnAction(e -> {
            JobApplicationDTO application = applicationBox.getValue();
            if (application == null) {
                statusLabel.setStyle("-fx-text-fill: #c0392b;");
                statusLabel.setText("Select a candidate first.");
                return;
            }
            if (datePicker.getValue() == null || timeField.getText().isBlank()
                    || typeBox.getValue() == null || interviewerField.getText().isBlank()) {
                statusLabel.setStyle("-fx-text-fill: #c0392b;");
                statusLabel.setText("Date, time, type and interviewer are required.");
                return;
            }
            LocalTime time;
            try {
                time = LocalTime.parse(timeField.getText().trim(), DateTimeFormatter.ofPattern("HH:mm"));
            } catch (Exception ex) {
                statusLabel.setStyle("-fx-text-fill: #c0392b;");
                statusLabel.setText("Time must be in HH:mm format, e.g. 14:30.");
                return;
            }

            LocalDateTime interviewDateTime = LocalDateTime.of(datePicker.getValue(), time);

            InterviewCreateRequest request = new InterviewCreateRequest();
            request.setApplicationId(application.getId());
            request.setInterviewDate(interviewDateTime);
            request.setInterviewType(typeBox.getValue());
            request.setInterviewer(interviewerField.getText().trim());
            request.setLocation(locationField.getText());

            scheduleButton.setDisable(true);
            UiUtils.runAsync(
                    () -> interviewService.create(request),
                    created -> javafx.application.Platform.runLater(() -> {
                        scheduleButton.setDisable(false);
                        statusLabel.setStyle("-fx-text-fill: #2e7d32;");
                        statusLabel.setText("Interview scheduled successfully.");
                        loadAllInterviews();
                    }),
                    error -> javafx.application.Platform.runLater(() -> {
                        scheduleButton.setDisable(false);
                        statusLabel.setStyle("-fx-text-fill: #c0392b;");
                        statusLabel.setText(error.getMessage());
                    })
            );
        });

        driveBox.setOnAction(e -> {
            JobDriveDTO drive = driveBox.getValue();
            if (drive != null) {
                UiUtils.runAsync(
                        () -> applicationService.getByDrive(drive.getId()),
                        apps -> javafx.application.Platform.runLater(() -> applicationBox.getItems().setAll(apps)),
                        error -> UiUtils.showError("Failed to load candidates: " + error.getMessage())
                );
            }
        });

        if (companyId != null) {
            UiUtils.runAsync(
                    jobDriveService::getAll,
                    allDrives -> javafx.application.Platform.runLater(() -> {
                        List<JobDriveDTO> mine = allDrives.stream()
                                .filter(d -> companyId.equals(d.getCompanyId()))
                                .toList();
                        driveBox.getItems().setAll(mine);
                    }),
                    error -> UiUtils.showError("Failed to load job drives: " + error.getMessage())
            );
        }

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        addRow(grid, 0, "Job Drive", driveBox);
        addRow(grid, 1, "Candidate", applicationBox);
        addRow(grid, 2, "Date", datePicker);
        addRow(grid, 3, "Time", timeField);
        addRow(grid, 4, "Type", typeBox);
        addRow(grid, 5, "Interviewer", interviewerField);
        addRow(grid, 6, "Location / Link", locationField);

        VBox formBox = new VBox(10, formHeading, grid, scheduleButton, statusLabel);
        formBox.setStyle("-fx-background-color: white; -fx-background-radius: 6; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        return formBox;
    }

    private void buildAllInterviewsTable() {
        allInterviewsTable = new TableView<>();
        allInterviewsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<InterviewRow, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("datePart"));

        TableColumn<InterviewRow, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("timePart"));

        TableColumn<InterviewRow, String> candidateCol = new TableColumn<>("Candidate");
        candidateCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("candidateName"));

        TableColumn<InterviewRow, String> typeCol = new TableColumn<>("Interview Type");
        typeCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("interviewType"));

        TableColumn<InterviewRow, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("status"));

        allInterviewsTable.getColumns().add(dateCol);
        allInterviewsTable.getColumns().add(timeCol);
        allInterviewsTable.getColumns().add(candidateCol);
        allInterviewsTable.getColumns().add(typeCol);
        allInterviewsTable.getColumns().add(statusCol);
    }

    private void loadAllInterviews() {
        UiUtils.runAsync(
                () -> aggregator.getAllInterviews(companyId),
                rows -> javafx.application.Platform.runLater(() -> allInterviewsTable.getItems().setAll(rows)),
                error -> UiUtils.showError("Failed to load interviews: " + error.getMessage())
        );
    }

    private void addRow(GridPane grid, int row, String label, Node field) {
        Label l = new Label(label + ":");
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #555555;");
        if (field instanceof TextField tf) {
            tf.setPrefWidth(280);
        }
        grid.add(l, 0, row);
        grid.add(field, 1, row);
    }
}