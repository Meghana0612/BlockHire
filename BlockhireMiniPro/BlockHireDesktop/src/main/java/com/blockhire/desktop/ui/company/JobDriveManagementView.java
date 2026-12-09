package com.blockhire.desktop.ui.company;

import com.blockhire.desktop.model.JobDriveCreateRequest;
import com.blockhire.desktop.model.JobDriveDTO;
import com.blockhire.desktop.model.JobDriveUpdateRequest;
import com.blockhire.desktop.service.JobDriveService;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;

public class JobDriveManagementView {

    private final JobDriveService jobDriveService = new JobDriveService();
    private final Long companyId;
    private final VBox root = new VBox(20);
    private TableView<JobDriveDTO> table;

    private TextField jobRoleField;
    private TextArea jobDescriptionArea;
    private TextField minCgpaField;
    private TextField eligibleBranchesField;
    private TextField maxBacklogsField;
    private TextField packageField;
    private TextField locationField;
    private DatePicker deadlinePicker;
    private ComboBox<String> statusBox;
    private Button saveButton;
    private Label formStatusLabel;
    private Long editingDriveId = null;

    public JobDriveManagementView(Long companyId) {
        this.companyId = companyId;
    }

    public Node build() {
        Label heading = new Label("Job Drives");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        VBox formSection = buildForm();
        buildTable();

        root.getChildren().setAll(heading, formSection, table);

        if (companyId != null) {
            loadDrives();
        }

        return root;
    }

    private VBox buildForm() {
        jobRoleField = new TextField();
        jobDescriptionArea = new TextArea();
        jobDescriptionArea.setPrefRowCount(2);
        jobDescriptionArea.setWrapText(true);
        minCgpaField = new TextField();
        eligibleBranchesField = new TextField();
        eligibleBranchesField.setPromptText("e.g. CSE,ECE,IT");
        maxBacklogsField = new TextField();
        packageField = new TextField();
        locationField = new TextField();
        deadlinePicker = new DatePicker();
        statusBox = new ComboBox<>();
        statusBox.getItems().addAll("UPCOMING", "ACTIVE", "CLOSED");
        statusBox.getSelectionModel().select("UPCOMING");

        formStatusLabel = new Label();
        formStatusLabel.setWrapText(true);

        saveButton = new Button("Create Drive");
        saveButton.setStyle("-fx-background-color: #1a2340; -fx-text-fill: white; -fx-padding: 8 20;");
        saveButton.setOnAction(e -> saveDrive());

        Button clearButton = new Button("Clear / New");
        clearButton.setOnAction(e -> resetForm());

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        addFormRow(grid, 0, "Job Role", jobRoleField);
        addFormRow(grid, 1, "Description", jobDescriptionArea);
        addFormRow(grid, 2, "Min CGPA", minCgpaField);
        addFormRow(grid, 3, "Eligible Branches", eligibleBranchesField);
        addFormRow(grid, 4, "Max Backlogs", maxBacklogsField);
        addFormRow(grid, 5, "Package (LPA)", packageField);
        addFormRow(grid, 6, "Location", locationField);
        addFormRow(grid, 7, "Deadline", deadlinePicker);
        addFormRow(grid, 8, "Status", statusBox);

        HBox buttonRow = new HBox(10, saveButton, clearButton);

        VBox formBox = new VBox(10, grid, buttonRow, formStatusLabel);
        formBox.setStyle("-fx-background-color: white; -fx-background-radius: 6; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        return formBox;
    }

    private void buildTable() {
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<JobDriveDTO, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("jobRole"));

        TableColumn<JobDriveDTO, Double> packageCol = new TableColumn<>("Package");
        packageCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("packageLpa"));

        TableColumn<JobDriveDTO, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("driveStatus"));

        TableColumn<JobDriveDTO, String> deadlineCol = new TableColumn<>("Deadline");
        deadlineCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("deadline"));

        TableColumn<JobDriveDTO, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setCellFactory(col -> new ActionCell());

        table.getColumns().add(roleCol);
        table.getColumns().add(packageCol);
        table.getColumns().add(statusCol);
        table.getColumns().add(deadlineCol);
        table.getColumns().add(actionCol);
    }

    private class ActionCell extends TableCell<JobDriveDTO, Void> {
        private final MenuButton menu = new MenuButton("Actions");
        private final MenuItem viewItem = new MenuItem("View Details");
        private final MenuItem editItem = new MenuItem("Edit");
        private final MenuItem closeItem = new MenuItem("Close Drive");
        private final MenuItem deleteItem = new MenuItem("Delete");

        ActionCell() {
            menu.getItems().addAll(viewItem, editItem, closeItem, deleteItem);
            viewItem.setOnAction(e -> viewDrive(getTableView().getItems().get(getIndex())));
            editItem.setOnAction(e -> loadIntoForm(getTableView().getItems().get(getIndex())));
            closeItem.setOnAction(e -> closeDrive(getTableView().getItems().get(getIndex())));
            deleteItem.setOnAction(e -> UiUtils.showConfirm(
                    "Delete this job drive? This cannot be undone.",
                    () -> deleteDrive(getTableView().getItems().get(getIndex()))));
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            if (empty) {
                setGraphic(null);
                return;
            }
            JobDriveDTO drive = getTableView().getItems().get(getIndex());
            closeItem.setDisable("CLOSED".equals(drive.getDriveStatus()));
            setGraphic(menu);
        }
    }

    private void viewDrive(JobDriveDTO drive) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Job Drive Details");
        alert.setHeaderText(drive.getJobRole());
        String content = "Description: " + (drive.getJobDescription() != null ? drive.getJobDescription() : "—") + "\n\n"
                + "Minimum CGPA: " + drive.getMinCgpa() + "\n"
                + "Eligible Branches: " + drive.getEligibleBranches() + "\n"
                + "Max Backlogs: " + drive.getMaxBacklogs() + "\n"
                + "Package: " + drive.getPackageLpa() + " LPA\n"
                + "Location: " + (drive.getLocation() != null ? drive.getLocation() : "—") + "\n"
                + "Deadline: " + drive.getDeadline() + "\n"
                + "Status: " + drive.getDriveStatus();
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void closeDrive(JobDriveDTO drive) {
        UiUtils.showConfirm("Close this job drive? Students will no longer be able to apply.", () -> {
            JobDriveUpdateRequest request = new JobDriveUpdateRequest();
            request.setJobRole(drive.getJobRole());
            request.setJobDescription(drive.getJobDescription());
            request.setMinCgpa(drive.getMinCgpa());
            request.setEligibleBranches(drive.getEligibleBranches());
            request.setMaxBacklogs(drive.getMaxBacklogs());
            request.setPackageLpa(drive.getPackageLpa());
            request.setLocation(drive.getLocation());
            request.setDeadline(drive.getDeadline());
            request.setDriveStatus("CLOSED");

            UiUtils.runAsync(
                    () -> jobDriveService.update(drive.getId(), request),
                    updated -> {
                        UiUtils.showInfo("Drive closed.");
                        loadDrives();
                    },
                    error -> UiUtils.showError("Failed to close drive: " + error.getMessage())
            );
        });
    }

    private void loadDrives() {
        UiUtils.runAsync(
                jobDriveService::getAll,
                allDrives -> javafx.application.Platform.runLater(() -> {
                    List<JobDriveDTO> mine = allDrives.stream()
                            .filter(d -> companyId.equals(d.getCompanyId()))
                            .toList();
                    table.getItems().setAll(mine);
                }),
                error -> UiUtils.showError("Failed to load job drives: " + error.getMessage())
        );
    }

    private void loadIntoForm(JobDriveDTO drive) {
        editingDriveId = drive.getId();
        jobRoleField.setText(drive.getJobRole());
        jobDescriptionArea.setText(drive.getJobDescription() != null ? drive.getJobDescription() : "");
        minCgpaField.setText(String.valueOf(drive.getMinCgpa()));
        eligibleBranchesField.setText(drive.getEligibleBranches());
        maxBacklogsField.setText(String.valueOf(drive.getMaxBacklogs()));
        packageField.setText(String.valueOf(drive.getPackageLpa()));
        locationField.setText(drive.getLocation() != null ? drive.getLocation() : "");
        deadlinePicker.setValue(drive.getDeadline());
        statusBox.getSelectionModel().select(drive.getDriveStatus());
        saveButton.setText("Update Drive");
        formStatusLabel.setText("");
    }

    private void resetForm() {
        editingDriveId = null;
        jobRoleField.clear();
        jobDescriptionArea.clear();
        minCgpaField.clear();
        eligibleBranchesField.clear();
        maxBacklogsField.clear();
        packageField.clear();
        locationField.clear();
        deadlinePicker.setValue(null);
        statusBox.getSelectionModel().select("UPCOMING");
        saveButton.setText("Create Drive");
        formStatusLabel.setText("");
    }

    private void saveDrive() {
        formStatusLabel.setStyle("-fx-text-fill: #c0392b;");

        if (companyId == null) {
            formStatusLabel.setText("Create your company profile first.");
            return;
        }
        if (jobRoleField.getText().isBlank() || eligibleBranchesField.getText().isBlank()
                || deadlinePicker.getValue() == null) {
            formStatusLabel.setText("Job role, eligible branches and deadline are required.");
            return;
        }

        double minCgpa, packageLpa;
        int maxBacklogs;
        try {
            minCgpa = Double.parseDouble(minCgpaField.getText().trim());
            maxBacklogs = Integer.parseInt(maxBacklogsField.getText().trim());
            packageLpa = Double.parseDouble(packageField.getText().trim());
        } catch (NumberFormatException ex) {
            formStatusLabel.setText("Min CGPA, Max Backlogs and Package must be valid numbers.");
            return;
        }

        LocalDate deadline = deadlinePicker.getValue();
        String status = statusBox.getValue();

        saveButton.setDisable(true);
        formStatusLabel.setText("");

        if (editingDriveId == null) {
            JobDriveCreateRequest request = new JobDriveCreateRequest();
            request.setCompanyId(companyId);
            request.setJobRole(jobRoleField.getText().trim());
            request.setJobDescription(jobDescriptionArea.getText());
            request.setMinCgpa(minCgpa);
            request.setEligibleBranches(eligibleBranchesField.getText().trim());
            request.setMaxBacklogs(maxBacklogs);
            request.setPackageLpa(packageLpa);
            request.setLocation(locationField.getText());
            request.setDeadline(deadline);
            request.setDriveStatus(status);

            UiUtils.runAsync(
                    () -> jobDriveService.create(request),
                    created -> onSaveDone("Job drive created successfully."),
                    error -> onSaveError(error.getMessage())
            );
        } else {
            JobDriveUpdateRequest request = new JobDriveUpdateRequest();
            request.setJobRole(jobRoleField.getText().trim());
            request.setJobDescription(jobDescriptionArea.getText());
            request.setMinCgpa(minCgpa);
            request.setEligibleBranches(eligibleBranchesField.getText().trim());
            request.setMaxBacklogs(maxBacklogs);
            request.setPackageLpa(packageLpa);
            request.setLocation(locationField.getText());
            request.setDeadline(deadline);
            request.setDriveStatus(status);

            UiUtils.runAsync(
                    () -> jobDriveService.update(editingDriveId, request),
                    updated -> onSaveDone("Job drive updated successfully."),
                    error -> onSaveError(error.getMessage())
            );
        }
    }

    private void onSaveDone(String message) {
        javafx.application.Platform.runLater(() -> {
            saveButton.setDisable(false);
            formStatusLabel.setStyle("-fx-text-fill: #2e7d32;");
            formStatusLabel.setText(message);
            resetForm();
            loadDrives();
        });
    }

    private void onSaveError(String message) {
        javafx.application.Platform.runLater(() -> {
            saveButton.setDisable(false);
            formStatusLabel.setStyle("-fx-text-fill: #c0392b;");
            formStatusLabel.setText(message);
        });
    }

    private void deleteDrive(JobDriveDTO drive) {
        UiUtils.runAsync(
                () -> {
                    jobDriveService.delete(drive.getId());
                    return null;
                },
                v -> {
                    UiUtils.showInfo("Job drive deleted.");
                    loadDrives();
                },
                error -> UiUtils.showError("Failed to delete: " + error.getMessage())
        );
    }

    private void addFormRow(GridPane grid, int row, String label, Node field) {
        Label l = new Label(label + ":");
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #555555;");
        if (field instanceof TextField tf) {
            tf.setPrefWidth(280);
        }
        grid.add(l, 0, row);
        grid.add(field, 1, row);
    }
}