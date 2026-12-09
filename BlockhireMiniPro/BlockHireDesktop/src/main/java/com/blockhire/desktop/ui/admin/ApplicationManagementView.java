package com.blockhire.desktop.ui.admin;

import com.blockhire.desktop.model.JobApplicationDTO;
import com.blockhire.desktop.service.ApplicationService;
import com.blockhire.desktop.ui.common.FormDialogs;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.util.Optional;

public class ApplicationManagementView {

    private final ApplicationService applicationService = new ApplicationService();
    private final VBox root = new VBox(16);
    private TableView<JobApplicationDTO> table;

    public Node build() {
        Label heading = new Label("All Applications");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        buildTable();

        root.getChildren().setAll(heading, table);
        loadApplications();

        return root;
    }

    private void buildTable() {
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<JobApplicationDTO, String> studentCol = new TableColumn<>("Student");
        studentCol.setCellValueFactory(new PropertyValueFactory<>("studentName"));

        TableColumn<JobApplicationDTO, String> companyCol = new TableColumn<>("Company");
        companyCol.setCellValueFactory(new PropertyValueFactory<>("companyName"));

        TableColumn<JobApplicationDTO, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("jobRole"));

        TableColumn<JobApplicationDTO, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<JobApplicationDTO, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("applicationDate"));

        TableColumn<JobApplicationDTO, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setCellFactory(col -> new ActionCell());

        table.getColumns().add(studentCol);
        table.getColumns().add(companyCol);
        table.getColumns().add(roleCol);
        table.getColumns().add(statusCol);
        table.getColumns().add(dateCol);
        table.getColumns().add(actionCol);
    }

    private class ActionCell extends TableCell<JobApplicationDTO, Void> {
        private final MenuButton menu = new MenuButton("Actions");
        private final MenuItem viewItem = new MenuItem("View Details");
        private final MenuItem updateItem = new MenuItem("Update Status");

        ActionCell() {
            menu.getItems().addAll(viewItem, updateItem);
            viewItem.setOnAction(e -> viewDetails(getTableView().getItems().get(getIndex())));
            updateItem.setOnAction(e -> updateStatus(getTableView().getItems().get(getIndex())));
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : menu);
        }
    }

    private void viewDetails(JobApplicationDTO app) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Application Details");
        alert.setHeaderText(app.getStudentName() + " — " + app.getCompanyName());
        alert.setContentText(
                "Roll Number: " + app.getRollNumber() + "\n"
                        + "Role: " + app.getJobRole() + "\n"
                        + "Applied On: " + app.getApplicationDate() + "\n"
                        + "Status: " + app.getStatus());
        alert.showAndWait();
    }

    private void updateStatus(JobApplicationDTO app) {
        Optional<String> result = FormDialogs.showStatusUpdateDialog(app.getStatus());
        result.ifPresent(newStatus -> UiUtils.runAsync(
                () -> applicationService.updateStatus(app.getId(), newStatus),
                updated -> {
                    UiUtils.showInfo("Status updated to " + newStatus + ".");
                    loadApplications();
                },
                error -> UiUtils.showError(error.getMessage())
        ));
    }

    private void loadApplications() {
        UiUtils.runAsync(
                applicationService::getAll,
                applications -> javafx.application.Platform.runLater(() -> table.getItems().setAll(applications)),
                error -> UiUtils.showError("Failed to load applications: " + error.getMessage())
        );
    }
}