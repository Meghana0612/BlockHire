package com.blockhire.desktop.ui.student;

import com.blockhire.desktop.model.JobApplicationDTO;
import com.blockhire.desktop.service.ApplicationService;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

public class ApplicationView {

    private final ApplicationService applicationService = new ApplicationService();
    private final Long studentId;
    private final VBox root = new VBox(16);

    public ApplicationView(Long studentId) {
        this.studentId = studentId;
    }

    public Node build() {
        Label heading = new Label("My Applications");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        TableView<JobApplicationDTO> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<JobApplicationDTO, String> companyCol = new TableColumn<>("Company");
        companyCol.setCellValueFactory(new PropertyValueFactory<>("companyName"));

        TableColumn<JobApplicationDTO, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("jobRole"));

        TableColumn<JobApplicationDTO, String> dateCol = new TableColumn<>("Applied On");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("applicationDate"));

        TableColumn<JobApplicationDTO, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().add(companyCol);
        table.getColumns().add(roleCol);
        table.getColumns().add(dateCol);
        table.getColumns().add(statusCol);

        root.getChildren().setAll(heading, table);

        UiUtils.runAsync(
                () -> applicationService.getByStudent(studentId),
                applications -> javafx.application.Platform.runLater(() -> table.getItems().setAll(applications)),
                error -> root.getChildren().add(new Label("Failed to load applications: " + error.getMessage()))
        );

        return root;
    }
}