package com.blockhire.desktop.ui.student;

import com.blockhire.desktop.model.ApplicationRequest;
import com.blockhire.desktop.model.JobDriveDTO;
import com.blockhire.desktop.model.StudentDTO;
import com.blockhire.desktop.service.ApplicationService;
import com.blockhire.desktop.service.JobDriveService;
import com.blockhire.desktop.service.StudentService;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.util.Arrays;

public class JobDriveView {

    private final JobDriveService jobDriveService = new JobDriveService();
    private final ApplicationService applicationService = new ApplicationService();
    private final StudentService studentService = new StudentService();
    private final Long studentId;
    private final VBox root = new VBox(16);
    private TableView<JobDriveDTO> table;

    // Cached so the Eligibility column can compute against real data
    // rather than always showing "unknown" — matches the same logic
    // used on the Student Dashboard's inline job table.
    private StudentDTO cachedStudent;

    public JobDriveView(Long studentId) {
        this.studentId = studentId;
    }

    public Node build() {
        Label heading = new Label("Active Job Drives");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<JobDriveDTO, String> companyCol = new TableColumn<>("Company");
        companyCol.setCellValueFactory(new PropertyValueFactory<>("companyName"));

        TableColumn<JobDriveDTO, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("jobRole"));

        TableColumn<JobDriveDTO, Double> packageCol = new TableColumn<>("Package (LPA)");
        packageCol.setCellValueFactory(new PropertyValueFactory<>("packageLpa"));

        TableColumn<JobDriveDTO, Double> minCgpaCol = new TableColumn<>("Min CGPA");
        minCgpaCol.setCellValueFactory(new PropertyValueFactory<>("minCgpa"));

        TableColumn<JobDriveDTO, Integer> maxBacklogsCol = new TableColumn<>("Max Backlogs");
        maxBacklogsCol.setCellValueFactory(new PropertyValueFactory<>("maxBacklogs"));

        TableColumn<JobDriveDTO, String> branchesCol = new TableColumn<>("Eligible Branches");
        branchesCol.setCellValueFactory(new PropertyValueFactory<>("eligibleBranches"));

        TableColumn<JobDriveDTO, String> deadlineCol = new TableColumn<>("Deadline");
        deadlineCol.setCellValueFactory(new PropertyValueFactory<>("deadline"));

        TableColumn<JobDriveDTO, Void> eligibilityCol = new TableColumn<>("Eligibility");
        eligibilityCol.setCellFactory(col -> new EligibilityCell());

        TableColumn<JobDriveDTO, Void> applyCol = new TableColumn<>("Action");
        applyCol.setCellFactory(col -> new TableCellApplyButton());

        table.getColumns().add(companyCol);
        table.getColumns().add(roleCol);
        table.getColumns().add(packageCol);
        table.getColumns().add(minCgpaCol);
        table.getColumns().add(maxBacklogsCol);
        table.getColumns().add(branchesCol);
        table.getColumns().add(deadlineCol);
        table.getColumns().add(eligibilityCol);
        table.getColumns().add(applyCol);

        root.getChildren().setAll(heading, table);
        loadStudentThenDrives();

        return root;
    }

    private void loadStudentThenDrives() {
        UiUtils.runAsync(
                () -> studentService.getById(studentId),
                student -> {
                    cachedStudent = student;
                    loadDrives();
                },
                error -> {
                    // Profile fetch failing shouldn't block browsing drives —
                    // eligibility will just show "Unknown" until it's available.
                    loadDrives();
                }
        );
    }

    private void loadDrives() {
        UiUtils.runAsync(
                jobDriveService::getActive,
                drives -> javafx.application.Platform.runLater(() -> table.getItems().setAll(drives)),
                error -> root.getChildren().add(new Label("Failed to load job drives: " + error.getMessage()))
        );
    }

    /** Mirrors the eligibility computation used on the Student Dashboard's job table. */
    private class EligibilityCell extends TableCell<JobDriveDTO, Void> {
        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            if (empty) {
                setGraphic(null);
                return;
            }
            JobDriveDTO drive = getTableView().getItems().get(getIndex());

            if (cachedStudent == null || cachedStudent.getCgpa() == null || cachedStudent.getBranch() == null) {
                Label unknown = new Label("Unknown");
                unknown.setStyle("-fx-text-fill: #888888;");
                setGraphic(unknown);
                return;
            }

            boolean cgpaOk = cachedStudent.getCgpa() >= drive.getMinCgpa();
            boolean backlogsOk = cachedStudent.getBacklogs() <= drive.getMaxBacklogs();
            boolean branchOk = Arrays.stream(drive.getEligibleBranches().split(","))
                    .map(String::trim)
                    .anyMatch(b -> b.equalsIgnoreCase(cachedStudent.getBranch().trim()));
            boolean eligible = cgpaOk && backlogsOk && branchOk;

            Label label = new Label(eligible ? "Eligible" : "Not Eligible");
            label.setStyle("-fx-font-weight: bold; -fx-text-fill: " + (eligible ? "#2e7d32" : "#c0392b") + ";");
            setGraphic(label);
        }
    }

    /** Custom cell rendering an "Apply" button per row, wired to the row's JobDriveDTO. */
    private class TableCellApplyButton extends TableCell<JobDriveDTO, Void> {
        private final Button applyButton = new Button("Apply");

        TableCellApplyButton() {
            applyButton.setStyle("-fx-background-color: #1a2340; -fx-text-fill: white; -fx-padding: 4 12;");
            applyButton.setOnAction(e -> {
                JobDriveDTO drive = getTableView().getItems().get(getIndex());
                apply(drive, applyButton);
            });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : applyButton);
        }
    }

    private void apply(JobDriveDTO drive, Button applyButton) {
        applyButton.setDisable(true);
        UiUtils.runAsync(
                () -> applicationService.apply(new ApplicationRequest(studentId, drive.getId())),
                applied -> {
                    applyButton.setDisable(false);
                    UiUtils.showInfo("Applied successfully to " + drive.getJobRole() + " at " + drive.getCompanyName());
                },
                error -> {
                    applyButton.setDisable(false);
                    UiUtils.showError(error.getMessage());
                }
        );
    }
}