package com.blockhire.desktop.ui.admin;

import com.blockhire.desktop.model.JobApplicationDTO;
import com.blockhire.desktop.service.ApplicationService;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class PlacementApprovalView {

    private final ApplicationService applicationService = new ApplicationService();
    private final VBox root = new VBox(24);
    private TableView<JobApplicationDTO> pendingTable;
    private TableView<JobApplicationDTO> historyTable;

    public Node build() {
        Label heading = new Label("Placement Approval");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        Label pendingHeading = new Label("Pending Placement Decisions (Offered Candidates)");
        pendingHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        buildPendingTable();

        Label historyHeading = new Label("Placement History");
        historyHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        buildHistoryTable();

        root.getChildren().setAll(heading, pendingHeading, pendingTable, historyHeading, historyTable);
        loadApplications();

        return root;
    }

    private void buildPendingTable() {
        pendingTable = new TableView<>();
        pendingTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        pendingTable.setPrefHeight(220);

        TableColumn<JobApplicationDTO, String> studentCol = new TableColumn<>("Selected Candidate");
        studentCol.setCellValueFactory(new PropertyValueFactory<>("studentName"));

        TableColumn<JobApplicationDTO, String> companyCol = new TableColumn<>("Company");
        companyCol.setCellValueFactory(new PropertyValueFactory<>("companyName"));

        TableColumn<JobApplicationDTO, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("jobRole"));

        TableColumn<JobApplicationDTO, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<JobApplicationDTO, Void> decisionCol = new TableColumn<>("Record Decision");
        decisionCol.setCellFactory(col -> new DecisionCell());

        pendingTable.getColumns().add(studentCol);
        pendingTable.getColumns().add(companyCol);
        pendingTable.getColumns().add(roleCol);
        pendingTable.getColumns().add(statusCol);
        pendingTable.getColumns().add(decisionCol);
    }

    private class DecisionCell extends TableCell<JobApplicationDTO, Void> {
        private final Button approveButton = new Button("Approve");
        private final Button rejectButton = new Button("Reject");
        private final HBox box = new HBox(8, approveButton, rejectButton);

        DecisionCell() {
            approveButton.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-padding: 4 12;");
            rejectButton.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-padding: 4 12;");

            approveButton.setOnAction(e -> approve(getTableView().getItems().get(getIndex())));
            rejectButton.setOnAction(e -> reject(getTableView().getItems().get(getIndex())));
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : box);
        }
    }

    private void buildHistoryTable() {
        historyTable = new TableView<>();
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        historyTable.setPrefHeight(220);

        TableColumn<JobApplicationDTO, String> studentCol = new TableColumn<>("Candidate");
        studentCol.setCellValueFactory(new PropertyValueFactory<>("studentName"));

        TableColumn<JobApplicationDTO, String> companyCol = new TableColumn<>("Company");
        companyCol.setCellValueFactory(new PropertyValueFactory<>("companyName"));

        TableColumn<JobApplicationDTO, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("jobRole"));

        TableColumn<JobApplicationDTO, String> statusCol = new TableColumn<>("Final Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        historyTable.getColumns().add(studentCol);
        historyTable.getColumns().add(companyCol);
        historyTable.getColumns().add(roleCol);
        historyTable.getColumns().add(statusCol);
    }

    private void loadApplications() {
        UiUtils.runAsync(
                applicationService::getAll,
                this::renderTables,
                error -> UiUtils.showError("Failed to load applications: " + error.getMessage())
        );
    }

    private void renderTables(List<JobApplicationDTO> applications) {
        javafx.application.Platform.runLater(() -> {
            List<JobApplicationDTO> pending = applications.stream()
                    .filter(a -> "OFFERED".equals(a.getStatus()))
                    .toList();
            List<JobApplicationDTO> history = applications.stream()
                    .filter(a -> "HIRED".equals(a.getStatus()) || "REJECTED".equals(a.getStatus()))
                    .toList();

            pendingTable.getItems().setAll(pending);
            historyTable.getItems().setAll(history);
        });
    }

    private void approve(JobApplicationDTO app) {
        UiUtils.runAsync(
                () -> applicationService.approve(app.getId()),
                updated -> {
                    UiUtils.showInfo(app.getStudentName() + " approved and placed (HIRED).");
                    loadApplications();
                },
                error -> UiUtils.showError(error.getMessage())
        );
    }

    private void reject(JobApplicationDTO app) {
        UiUtils.showConfirm("Reject " + app.getStudentName() + "'s offer? This cannot be undone.", () ->
                UiUtils.runAsync(
                        () -> applicationService.updateStatus(app.getId(), "REJECTED"),
                        updated -> {
                            UiUtils.showInfo("Offer rejected for " + app.getStudentName() + ".");
                            loadApplications();
                        },
                        error -> UiUtils.showError(error.getMessage())
                ));
    }
}