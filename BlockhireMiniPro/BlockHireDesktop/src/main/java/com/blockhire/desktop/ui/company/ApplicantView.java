package com.blockhire.desktop.ui.company;

import com.blockhire.desktop.model.*;
import com.blockhire.desktop.service.*;
import com.blockhire.desktop.ui.common.FileOpenUtil;
import com.blockhire.desktop.ui.common.FormDialogs;
import com.blockhire.desktop.ui.common.UiUtils;
import com.blockhire.desktop.ui.company.model.ApplicantRow;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

public class ApplicantView {

    private final CompanyDataAggregator aggregator = new CompanyDataAggregator();
    private final StudentService studentService = new StudentService();
    private final ApplicationService applicationService = new ApplicationService();
    private final InterviewService interviewService = new InterviewService();
    private final EvaluationService evaluationService = new EvaluationService();
    private final BlockchainService blockchainService = new BlockchainService();

    private final Long companyId;
    private final VBox root = new VBox(16);
    private TableView<ApplicantRow> table;

    public ApplicantView(Long companyId) {
        this.companyId = companyId;
    }

    public Node build() {
        Label heading = new Label("Applicants");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        buildTable();
        root.getChildren().setAll(heading, table);

        if (companyId != null) {
            loadApplicants();
        }

        return root;
    }

    private void buildTable() {
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<ApplicantRow, String> nameCol = new TableColumn<>("Student");
        nameCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("studentName"));

        TableColumn<ApplicantRow, String> branchCol = new TableColumn<>("Branch");
        branchCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("branch"));

        TableColumn<ApplicantRow, Double> cgpaCol = new TableColumn<>("CGPA");
        cgpaCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("cgpa"));

        TableColumn<ApplicantRow, String> resumeCol = new TableColumn<>("Resume");
        resumeCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("resumeStatus"));

        TableColumn<ApplicantRow, String> statusCol = new TableColumn<>("Application Status");
        statusCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("status"));

        TableColumn<ApplicantRow, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(col -> new ActionsCell());

        table.getColumns().add(nameCol);
        table.getColumns().add(branchCol);
        table.getColumns().add(cgpaCol);
        table.getColumns().add(resumeCol);
        table.getColumns().add(statusCol);
        table.getColumns().add(actionsCol);
    }

    private class ActionsCell extends TableCell<ApplicantRow, Void> {
        private final MenuButton menu = new MenuButton("Actions");

        ActionsCell() {
            MenuItem viewProfile = new MenuItem("View Profile");
            MenuItem viewResume = new MenuItem("View Resume");
            MenuItem verifyDocument = new MenuItem("Verify Document");
            MenuItem shortlist = new MenuItem("Shortlist");
            MenuItem reject = new MenuItem("Reject");
            MenuItem scheduleInterview = new MenuItem("Schedule Interview");
            MenuItem evaluate = new MenuItem("Evaluate");
            MenuItem select = new MenuItem("Select");

            viewProfile.setOnAction(e -> doViewProfile(row()));
            viewResume.setOnAction(e -> doViewResume(row()));
            verifyDocument.setOnAction(e -> doVerifyDocument(row()));
            shortlist.setOnAction(e -> doUpdateStatus(row(), "SHORTLISTED"));
            reject.setOnAction(e -> doUpdateStatus(row(), "REJECTED"));
            scheduleInterview.setOnAction(e -> doScheduleInterview(row()));
            evaluate.setOnAction(e -> doEvaluate(row()));
            select.setOnAction(e -> doUpdateStatus(row(), "SELECTED"));

            menu.getItems().addAll(viewProfile, viewResume, verifyDocument, new SeparatorMenuItem(),
                    shortlist, reject, scheduleInterview, evaluate, select);
        }

        private ApplicantRow row() {
            return getTableView().getItems().get(getIndex());
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : menu);
        }
    }

    private void loadApplicants() {
        table.getItems().clear();
        UiUtils.runAsync(
                () -> aggregator.getAllApplicants(companyId),
                rows -> javafx.application.Platform.runLater(() -> table.getItems().setAll(rows)),
                error -> UiUtils.showError("Failed to load applicants: " + error.getMessage())
        );
    }

    // ---------- Actions ----------

    private void doViewProfile(ApplicantRow row) {
        if (row.getStudent() != null) {
            FormDialogs.showProfileDialog(row.getStudent());
        } else {
            UiUtils.runAsync(
                    () -> studentService.getById(row.getStudentId()),
                    FormDialogs::showProfileDialog,
                    error -> UiUtils.showError("Failed to load profile: " + error.getMessage())
            );
        }
    }

    private void doViewResume(ApplicantRow row) {
        UiUtils.runAsync(
                () -> studentService.downloadResumeFile(row.getStudentId()),
                bytes -> {
                    try {
                        FileOpenUtil.openPdfBytes(bytes, row.getStudentName() + "_resume.pdf");
                    } catch (Exception ex) {
                        UiUtils.showError("Could not open resume: " + ex.getMessage());
                    }
                },
                error -> UiUtils.showError("Failed to download resume: " + error.getMessage())
        );
    }

    private void doVerifyDocument(ApplicantRow row) {
        UiUtils.runAsync(
                () -> {
                    DocumentDTO resume = studentService.getResume(row.getStudentId());
                    if (resume.getFileHash() == null) {
                        return (DocumentVerifyResponse) null;
                    }
                    return blockchainService.verifyDocument(row.getStudentId(), "RESUME", resume.getFileHash());
                },
                response -> {
                    if (response == null) {
                        UiUtils.showInfo("No resume hash available to verify for this student.");
                    } else if (response.isVerified()) {
                        UiUtils.showInfo("✓ Verified — this resume's hash is recorded on the blockchain.");
                    } else {
                        UiUtils.showInfo("✗ Not verified — no matching record found on the blockchain.");
                    }
                },
                error -> UiUtils.showError("Verification failed: " + error.getMessage())
        );
    }

    private void doUpdateStatus(ApplicantRow row, String newStatus) {
        UiUtils.runAsync(
                () -> applicationService.updateStatus(row.getApplicationId(), newStatus),
                updated -> {
                    UiUtils.showInfo("Status updated to " + newStatus + ".");
                    loadApplicants();
                },
                error -> UiUtils.showError(error.getMessage())
        );
    }

    private void doScheduleInterview(ApplicantRow row) {
        Optional<InterviewCreateRequest> result = FormDialogs.showScheduleInterviewDialog(row.getApplicationId());
        result.ifPresent(request -> UiUtils.runAsync(
                () -> interviewService.create(request),
                created -> {
                    UiUtils.showInfo("Interview scheduled for " + row.getStudentName() + ".");
                    loadApplicants();
                },
                error -> UiUtils.showError(error.getMessage())
        ));
    }

    private void doEvaluate(ApplicantRow row) {
        Optional<EvaluationCreateRequest> result = FormDialogs.showEvaluationDialog(row.getApplicationId());
        result.ifPresent(request -> UiUtils.runAsync(
                () -> evaluationService.create(request),
                created -> UiUtils.showInfo("Evaluation recorded for " + row.getStudentName() + "."),
                error -> UiUtils.showError(error.getMessage())
        ));
    }
}