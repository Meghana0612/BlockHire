package com.blockhire.desktop.ui.student;

import com.blockhire.desktop.MainApp;
import com.blockhire.desktop.model.DocumentDTO;
import com.blockhire.desktop.model.JobApplicationDTO;
import com.blockhire.desktop.model.JobDriveDTO;
import com.blockhire.desktop.model.StudentDTO;
import com.blockhire.desktop.service.ApiException;
import com.blockhire.desktop.service.ApplicationService;
import com.blockhire.desktop.service.JobDriveService;
import com.blockhire.desktop.service.StudentService;
import com.blockhire.desktop.session.SessionManager;
import com.blockhire.desktop.ui.auth.LoginView;
import com.blockhire.desktop.ui.common.*;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.util.Arrays;
import java.util.List;

public class StudentDashboardView {

    private final StudentService studentService = new StudentService();
    private final JobDriveService jobDriveService = new JobDriveService();
    private final ApplicationService applicationService = new ApplicationService();

    private DashboardShell shell;
    private Long studentId;

    private Label welcomeLabel;
    private StatCard cgpaCard;
    private StatCard backlogsCard;
    private StatCard applicationsCard;
    private StatCard shortlistedCard;
    private StatCard offersCard;
    private VBox profileBox;
    private VBox resumeBox;
    private VBox certificateBox;
    private TableView<JobDriveDTO> jobsTable;
    private TableView<JobApplicationDTO> applicationsTable;

    private StudentDTO cachedStudent;

    public Parent build() {
        var user = SessionManager.getCurrentUser();
        studentId = user.getProfileId();

        List<NavItem> items = List.of(
                new NavItem("Dashboard", this::showDashboard),
                new NavItem("My Profile", () -> shell.setContent(new StudentProfileView(studentId, this::showDashboard).build())),
                new NavItem("Resume & Certificates", () -> shell.setContent(new ResumeUploadView(studentId).build())),
                new NavItem("Job Opportunities", () -> shell.setContent(new JobDriveView(studentId).build())),
                new NavItem("My Applications", () -> shell.setContent(new ApplicationView(studentId).build())),
                new NavItem("Interviews", () -> shell.setContent(new InterviewView(studentId).build())),
                new NavItem("Offers", () -> shell.setContent(new OfferView(studentId).build())),
                new NavItem("Blockchain Verification", () -> shell.setContent(new BlockchainVerificationView(studentId).build()))
        );

        shell = new DashboardShell("BlockHire", "Student Dashboard", user.getFullName(), user.getRole(),
                items, this::logout);

        showDashboard();
        return shell.build();
    }

    // ==================================================================
    // Main composite dashboard
    // ==================================================================

    private void showDashboard() {
        if (studentId == null) {
            shell.setContent(new Label("No student profile found for this account."));
            return;
        }

        ScrollPane scrollPane = buildDashboardSkeleton();
        shell.setContent(scrollPane);

        loadProfileAndCards();
        loadResumeSection();
        loadCertificateSection();
        loadJobOpportunities();
        loadApplicationsSummary();
    }

    private ScrollPane buildDashboardSkeleton() {
        welcomeLabel = new Label("Welcome...");
        welcomeLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        welcomeLabel.setStyle("-fx-text-fill: #1a2340;");

        cgpaCard = new StatCard("--", "CGPA", "#1a2340");
        backlogsCard = new StatCard("--", "Backlogs", "#c0392b");
        applicationsCard = new StatCard("--", "Applications", "#1a2340");
        shortlistedCard = new StatCard("--", "Shortlisted", "#e0a800");
        offersCard = new StatCard("--", "Offers", "#2e7d32");

        HBox cardsRow = new HBox(16, cgpaCard, backlogsCard, applicationsCard, shortlistedCard, offersCard);

        profileBox = sectionContainer();
        profileBox.getChildren().add(new Label("Loading profile..."));

        resumeBox = sectionContainer();
        resumeBox.getChildren().add(new Label("Loading resume status..."));

        certificateBox = sectionContainer();
        certificateBox.getChildren().add(new Label("Loading certificate status..."));

        HBox documentsRow = new HBox(16, resumeBox, certificateBox);
        HBox.setHgrow(resumeBox, Priority.ALWAYS);
        HBox.setHgrow(certificateBox, Priority.ALWAYS);
        resumeBox.setPrefWidth(0);
        certificateBox.setPrefWidth(0);

        Label profileHeading = sectionHeading("My Profile");
        Label documentsHeading = sectionHeading("Resume & Certificates");
        Label jobsHeading = sectionHeading("Job Opportunities");
        Label applicationsHeading = sectionHeading("My Applications");

        buildJobsTable();
        buildApplicationsTable();

        VBox content = new VBox(24,
                welcomeLabel,
                cardsRow,
                profileHeading, profileBox,
                documentsHeading, documentsRow,
                jobsHeading, jobsTable,
                applicationsHeading, applicationsTable
        );
        content.setPadding(new Insets(4, 4, 24, 4));

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        return scrollPane;
    }

    private VBox sectionContainer() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(18));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 6; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        return box;
    }

    private Label sectionHeading(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");
        return label;
    }

    private void loadProfileAndCards() {
        UiUtils.runAsync(
                () -> studentService.getById(studentId),
                this::renderProfileAndCards,
                error -> javafx.application.Platform.runLater(() ->
                        profileBox.getChildren().setAll(new Label("Failed to load profile: " + error.getMessage())))
        );
    }

    private void renderProfileAndCards(StudentDTO student) {
        cachedStudent = student;
        javafx.application.Platform.runLater(() -> {
            welcomeLabel.setText("Welcome, " + student.getFullName());

            cgpaCard.setValue(student.getCgpa() != null ? String.valueOf(student.getCgpa()) : "--");
            backlogsCard.setValue(String.valueOf(student.getBacklogs()));

            javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
            grid.setHgap(16);
            grid.setVgap(10);
            addProfileRow(grid, 0, "Name", student.getFullName());
            addProfileRow(grid, 1, "Roll Number", nullSafe(student.getRollNumber(), "Not set"));
            addProfileRow(grid, 2, "Branch", nullSafe(student.getBranch(), "Not set"));
            addProfileRow(grid, 3, "CGPA", student.getCgpa() != null ? String.valueOf(student.getCgpa()) : "Not set");
            addProfileRow(grid, 4, "Backlogs", String.valueOf(student.getBacklogs()));
            addProfileRow(grid, 5, "Phone", nullSafe(student.getPhone(), "Not set"));

            profileBox.getChildren().setAll(grid);

            if (!jobsTable.getItems().isEmpty()) {
                jobsTable.refresh();
            }
        });
    }

    private void addProfileRow(javafx.scene.layout.GridPane grid, int row, String label, String value) {
        Label l = new Label(label + ":");
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #555555;");
        Label v = new Label(value);
        grid.add(l, 0, row);
        grid.add(v, 1, row);
    }

    private String nullSafe(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value;
    }

    private void loadResumeSection() {
        UiUtils.runAsync(
                () -> studentService.getResume(studentId),
                doc -> renderDocumentSection(resumeBox, "Resume", "RESUME", doc),
                error -> renderDocumentSection(resumeBox, "Resume", "RESUME", null)
        );
    }

    private void loadCertificateSection() {
        UiUtils.runAsync(
                () -> studentService.getCertificate(studentId),
                doc -> renderDocumentSection(certificateBox, "Certificate", "CERTIFICATE", doc),
                error -> renderDocumentSection(certificateBox, "Certificate", "CERTIFICATE", null)
        );
    }

    private void renderDocumentSection(VBox box, String niceLabel, String documentType, DocumentDTO doc) {
        javafx.application.Platform.runLater(() -> {
            Label title = new Label(niceLabel);
            title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

            Label statusLabel;
            Label verificationLabel;
            Button viewButton = new Button("View " + niceLabel);
            viewButton.setStyle("-fx-padding: 6 14;");
            viewButton.setDisable(doc == null);

            if (doc == null) {
                statusLabel = new Label("Status: NOT UPLOADED");
                statusLabel.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
                verificationLabel = new Label("Blockchain: Not applicable");
                verificationLabel.setStyle("-fx-text-fill: #888888; -fx-font-size: 12px;");
            } else {
                boolean verified = doc.getBlockchainTxHash() != null;
                statusLabel = new Label("Status: " + (verified ? "BLOCKCHAIN_VERIFIED" : "UPLOADED"));
                statusLabel.setStyle("-fx-text-fill: " + (verified ? "#2e7d32" : "#e0a800") + "; -fx-font-weight: bold;");

                verificationLabel = new Label(verified
                        ? "✓ Blockchain Verified — Tx: " + doc.getBlockchainTxHash()
                        : "✗ Not yet recorded on blockchain");
                verificationLabel.setStyle("-fx-text-fill: " + (verified ? "#2e7d32" : "#888888") + "; -fx-font-size: 12px;");
                verificationLabel.setWrapText(true);

                viewButton.setOnAction(e -> openDocument(documentType, niceLabel));
            }

            Button uploadButton = new Button("Upload " + niceLabel);
            uploadButton.setStyle("-fx-background-color: #1a2340; -fx-text-fill: white; -fx-padding: 6 14;");
            uploadButton.setOnAction(e -> chooseAndUpload(documentType, niceLabel, box));

            Label progressLabel = new Label();
            progressLabel.setWrapText(true);
            progressLabel.setStyle("-fx-font-size: 12px;");

            HBox buttonRow = new HBox(10, uploadButton, viewButton);

            box.getChildren().setAll(title, statusLabel, verificationLabel, buttonRow, progressLabel);
        });
    }

    private void chooseAndUpload(String documentType, String niceLabel, VBox box) {
        Window window = shell.build().getScene() != null ? shell.build().getScene().getWindow() : null;
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select " + niceLabel + " PDF");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File selected = chooser.showOpenDialog(window);
        if (selected == null) {
            return;
        }

        Label progress = new Label("Uploading and recording on blockchain — this may take a few seconds...");
        progress.setStyle("-fx-text-fill: #555555; -fx-font-size: 12px;");
        box.getChildren().add(progress);

        UiUtils.runAsync(
                () -> documentType.equals("RESUME")
                        ? studentService.uploadResume(studentId, selected)
                        : studentService.uploadCertificate(studentId, selected),
                doc -> {
                    renderDocumentSection(box, niceLabel, documentType, doc);
                    UiUtils.showInfo(niceLabel + " uploaded successfully.");
                    loadApplicationsSummary();
                },
                error -> {
                    String message = error instanceof ApiException ? error.getMessage() : "Upload failed.";
                    javafx.application.Platform.runLater(() -> UiUtils.showError(message));
                    renderDocumentSection(box, niceLabel, documentType, null);
                }
        );
    }

    private void openDocument(String documentType, String niceLabel) {
        UiUtils.runAsync(
                () -> documentType.equals("RESUME")
                        ? studentService.downloadResumeFile(studentId)
                        : studentService.downloadCertificateFile(studentId),
                bytes -> {
                    try {
                        FileOpenUtil.openPdfBytes(bytes, niceLabel.toLowerCase() + ".pdf");
                    } catch (Exception ex) {
                        UiUtils.showError("Could not open file: " + ex.getMessage());
                    }
                },
                error -> UiUtils.showError("Failed to download " + niceLabel.toLowerCase() + ": " + error.getMessage())
        );
    }

    private void buildJobsTable() {
        jobsTable = new TableView<>();
        jobsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        jobsTable.setPrefHeight(260);

        TableColumn<JobDriveDTO, String> companyCol = new TableColumn<>("Company");
        companyCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("companyName"));

        TableColumn<JobDriveDTO, String> roleCol = new TableColumn<>("Job Role");
        roleCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("jobRole"));

        TableColumn<JobDriveDTO, Double> packageCol = new TableColumn<>("Package (LPA)");
        packageCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("packageLpa"));

        TableColumn<JobDriveDTO, Double> minCgpaCol = new TableColumn<>("Minimum CGPA");
        minCgpaCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("minCgpa"));

        TableColumn<JobDriveDTO, String> deadlineCol = new TableColumn<>("Deadline");
        deadlineCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("deadline"));

        TableColumn<JobDriveDTO, Void> eligibilityCol = new TableColumn<>("Eligibility");
        eligibilityCol.setCellFactory(col -> new EligibilityCell());

        TableColumn<JobDriveDTO, Void> applyCol = new TableColumn<>("Apply");
        applyCol.setCellFactory(col -> new ApplyCell());

        jobsTable.getColumns().add(companyCol);
        jobsTable.getColumns().add(roleCol);
        jobsTable.getColumns().add(packageCol);
        jobsTable.getColumns().add(minCgpaCol);
        jobsTable.getColumns().add(deadlineCol);
        jobsTable.getColumns().add(eligibilityCol);
        jobsTable.getColumns().add(applyCol);
    }

    private void loadJobOpportunities() {
        UiUtils.runAsync(
                jobDriveService::getActive,
                drives -> javafx.application.Platform.runLater(() -> jobsTable.getItems().setAll(drives)),
                error -> UiUtils.showError("Failed to load job opportunities: " + error.getMessage())
        );
    }

    private class EligibilityCell extends TableCell<JobDriveDTO, Void> {
        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            if (empty) {
                setGraphic(null);
                return;
            }
            JobDriveDTO drive = getTableView().getItems().get(getIndex());
            boolean eligible = isEligible(drive);
            Label label = new Label(eligible ? "Eligible" : "Not Eligible");
            label.setStyle("-fx-font-weight: bold; -fx-text-fill: " + (eligible ? "#2e7d32" : "#c0392b") + ";");
            setGraphic(label);
        }
    }

    private boolean isEligible(JobDriveDTO drive) {
        if (cachedStudent == null || cachedStudent.getCgpa() == null || cachedStudent.getBranch() == null) {
            return false;
        }
        boolean cgpaOk = cachedStudent.getCgpa() >= drive.getMinCgpa();
        boolean backlogsOk = cachedStudent.getBacklogs() <= drive.getMaxBacklogs();
        boolean branchOk = Arrays.stream(drive.getEligibleBranches().split(","))
                .map(String::trim)
                .anyMatch(b -> b.equalsIgnoreCase(cachedStudent.getBranch().trim()));
        return cgpaOk && backlogsOk && branchOk;
    }

    private class ApplyCell extends TableCell<JobDriveDTO, Void> {
        private final Button applyButton = new Button("Apply");

        ApplyCell() {
            applyButton.setStyle("-fx-background-color: #1a2340; -fx-text-fill: white; -fx-padding: 4 14;");
            applyButton.setOnAction(e -> {
                JobDriveDTO drive = getTableView().getItems().get(getIndex());
                applyToDrive(drive, applyButton);
            });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : applyButton);
        }
    }

    private void applyToDrive(JobDriveDTO drive, Button applyButton) {
        applyButton.setDisable(true);
        UiUtils.runAsync(
                () -> applicationService.apply(new com.blockhire.desktop.model.ApplicationRequest(studentId, drive.getId())),
                applied -> {
                    applyButton.setDisable(false);
                    UiUtils.showInfo("Applied successfully to " + drive.getJobRole() + " at " + drive.getCompanyName());
                    loadApplicationsSummary();
                },
                error -> {
                    applyButton.setDisable(false);
                    UiUtils.showError(error.getMessage());
                }
        );
    }

    private void buildApplicationsTable() {
        applicationsTable = new TableView<>();
        applicationsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        applicationsTable.setPrefHeight(220);

        TableColumn<JobApplicationDTO, String> companyCol = new TableColumn<>("Company");
        companyCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("companyName"));

        TableColumn<JobApplicationDTO, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("jobRole"));

        TableColumn<JobApplicationDTO, String> dateCol = new TableColumn<>("Applied Date");
        dateCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("applicationDate"));

        TableColumn<JobApplicationDTO, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("status"));

        applicationsTable.getColumns().add(companyCol);
        applicationsTable.getColumns().add(roleCol);
        applicationsTable.getColumns().add(dateCol);
        applicationsTable.getColumns().add(statusCol);
    }

    private void loadApplicationsSummary() {
        UiUtils.runAsync(
                () -> applicationService.getByStudent(studentId),
                this::renderApplicationsSummary,
                error -> UiUtils.showError("Failed to load applications: " + error.getMessage())
        );
    }

    private void renderApplicationsSummary(List<JobApplicationDTO> applications) {
        javafx.application.Platform.runLater(() -> {
            applicationsTable.getItems().setAll(applications);

            long total = applications.size();
            long shortlisted = applications.stream()
                    .filter(a -> "SHORTLISTED".equals(a.getStatus()) || "INTERVIEW".equals(a.getStatus())
                            || "SELECTED".equals(a.getStatus()))
                    .count();
            long offered = applications.stream()
                    .filter(a -> "OFFERED".equals(a.getStatus()) || "HIRED".equals(a.getStatus()))
                    .count();

            applicationsCard.setValue(String.valueOf(total));
            shortlistedCard.setValue(String.valueOf(shortlisted));
            offersCard.setValue(String.valueOf(offered));
        });
    }

    private void logout() {
        SessionManager.clear();
        MainApp.setRoot(new LoginView().build());
    }
}