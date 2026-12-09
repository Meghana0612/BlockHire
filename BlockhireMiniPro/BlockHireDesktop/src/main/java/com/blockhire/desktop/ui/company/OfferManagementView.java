package com.blockhire.desktop.ui.company;

import com.blockhire.desktop.model.JobApplicationDTO;
import com.blockhire.desktop.model.JobDriveDTO;
import com.blockhire.desktop.model.OfferCreateRequest;
import com.blockhire.desktop.service.ApplicationService;
import com.blockhire.desktop.service.CompanyDataAggregator;
import com.blockhire.desktop.service.JobDriveService;
import com.blockhire.desktop.service.OfferService;
import com.blockhire.desktop.ui.common.UiUtils;
import com.blockhire.desktop.ui.company.model.OfferRow;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.List;

public class OfferManagementView {

    private final JobDriveService jobDriveService = new JobDriveService();
    private final ApplicationService applicationService = new ApplicationService();
    private final OfferService offerService = new OfferService();
    private final CompanyDataAggregator aggregator = new CompanyDataAggregator();

    private final Long companyId;
    private final VBox root = new VBox(20);
    private ComboBox<JobApplicationDTO> applicationBox;
    private TableView<OfferRow> allOffersTable;

    public OfferManagementView(Long companyId) {
        this.companyId = companyId;
    }

    public Node build() {
        Label heading = new Label("Offer Management");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        VBox formSection = buildForm();
        buildAllOffersTable();

        Label allHeading = new Label("All Offers");
        allHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        root.getChildren().setAll(heading, formSection, allHeading, allOffersTable);

        if (companyId != null) {
            loadAllOffers();
        }

        return root;
    }

    private VBox buildForm() {
        Label formHeading = new Label("Generate a New Offer");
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

        DatePicker offerDatePicker = new DatePicker(java.time.LocalDate.now());
        TextField packageField = new TextField();
        TextField positionField = new TextField();

        Label statusLabel = new Label();
        statusLabel.setWrapText(true);

        Button generateButton = new Button("Generate Offer");
        generateButton.setStyle("-fx-background-color: #1a2340; -fx-text-fill: white; -fx-padding: 8 20;");
        generateButton.setOnAction(e -> {
            JobApplicationDTO application = applicationBox.getValue();
            if (application == null) {
                statusLabel.setStyle("-fx-text-fill: #c0392b;");
                statusLabel.setText("Select a candidate first.");
                return;
            }
            if (offerDatePicker.getValue() == null || packageField.getText().isBlank()
                    || positionField.getText().isBlank()) {
                statusLabel.setStyle("-fx-text-fill: #c0392b;");
                statusLabel.setText("Offer date, package and position are all required.");
                return;
            }

            double packageOffered;
            try {
                packageOffered = Double.parseDouble(packageField.getText().trim());
            } catch (NumberFormatException ex) {
                statusLabel.setStyle("-fx-text-fill: #c0392b;");
                statusLabel.setText("Package must be a valid number.");
                return;
            }

            OfferCreateRequest request = new OfferCreateRequest();
            request.setApplicationId(application.getId());
            request.setOfferDate(offerDatePicker.getValue());
            request.setPackageOffered(packageOffered);
            request.setPosition(positionField.getText().trim());

            generateButton.setDisable(true);
            UiUtils.runAsync(
                    () -> offerService.create(request),
                    created -> javafx.application.Platform.runLater(() -> {
                        generateButton.setDisable(false);
                        statusLabel.setStyle("-fx-text-fill: #2e7d32;");
                        statusLabel.setText("Offer generated successfully.");
                        loadAllOffers();
                    }),
                    error -> javafx.application.Platform.runLater(() -> {
                        generateButton.setDisable(false);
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
        addRow(grid, 2, "Offer Date", offerDatePicker);
        addRow(grid, 3, "Package (LPA)", packageField);
        addRow(grid, 4, "Role", positionField);

        VBox formBox = new VBox(10, formHeading, grid, generateButton, statusLabel);
        formBox.setStyle("-fx-background-color: white; -fx-background-radius: 6; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        return formBox;
    }

    private void buildAllOffersTable() {
        allOffersTable = new TableView<>();
        allOffersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<OfferRow, String> candidateCol = new TableColumn<>("Candidate");
        candidateCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("candidateName"));

        TableColumn<OfferRow, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("position"));

        TableColumn<OfferRow, Double> packageCol = new TableColumn<>("Package (LPA)");
        packageCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("packageOffered"));

        TableColumn<OfferRow, String> dateCol = new TableColumn<>("Offer Date");
        dateCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("offerDate"));

        TableColumn<OfferRow, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("offerStatus"));

        allOffersTable.getColumns().add(candidateCol);
        allOffersTable.getColumns().add(roleCol);
        allOffersTable.getColumns().add(packageCol);
        allOffersTable.getColumns().add(dateCol);
        allOffersTable.getColumns().add(statusCol);
    }

    private void loadAllOffers() {
        UiUtils.runAsync(
                () -> aggregator.getAllOffers(companyId),
                rows -> javafx.application.Platform.runLater(() -> allOffersTable.getItems().setAll(rows)),
                error -> UiUtils.showError("Failed to load offers: " + error.getMessage())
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