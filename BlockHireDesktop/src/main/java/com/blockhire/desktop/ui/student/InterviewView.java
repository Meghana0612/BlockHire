package com.blockhire.desktop.ui.student;

import com.blockhire.desktop.model.InterviewDTO;
import com.blockhire.desktop.model.JobApplicationDTO;
import com.blockhire.desktop.service.ApplicationService;
import com.blockhire.desktop.service.InterviewService;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class InterviewView {

    private final ApplicationService applicationService = new ApplicationService();
    private final InterviewService interviewService = new InterviewService();
    private final Long studentId;
    private final VBox root = new VBox(16);
    private TableView<InterviewDTO> table;

    public InterviewView(Long studentId) {
        this.studentId = studentId;
    }

    public Node build() {
        Label heading = new Label("Interviews");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        ComboBox<JobApplicationDTO> applicationBox = new ComboBox<>();
        applicationBox.setPromptText("Select an application to view its interviews");
        applicationBox.setMaxWidth(500);
        applicationBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(JobApplicationDTO app) {
                return app == null ? "" : app.getCompanyName() + " — " + app.getJobRole() + " (" + app.getStatus() + ")";
            }

            @Override
            public JobApplicationDTO fromString(String string) {
                return null;
            }
        });

        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<InterviewDTO, String> dateCol = new TableColumn<>("Date/Time");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("interviewDate"));

        TableColumn<InterviewDTO, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("interviewType"));

        TableColumn<InterviewDTO, String> interviewerCol = new TableColumn<>("Interviewer");
        interviewerCol.setCellValueFactory(new PropertyValueFactory<>("interviewer"));

        TableColumn<InterviewDTO, String> locationCol = new TableColumn<>("Location / Link");
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));

        TableColumn<InterviewDTO, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().add(dateCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(interviewerCol);
        table.getColumns().add(locationCol);
        table.getColumns().add(statusCol);

        applicationBox.setOnAction(e -> {
            JobApplicationDTO selected = applicationBox.getValue();
            if (selected != null) {
                loadInterviews(selected.getId());
            }
        });

        root.getChildren().setAll(heading, applicationBox, table);

        UiUtils.runAsync(
                () -> applicationService.getByStudent(studentId),
                applications -> javafx.application.Platform.runLater(() -> {
                    applicationBox.getItems().setAll(applications);
                    if (!applications.isEmpty()) {
                        applicationBox.getSelectionModel().selectFirst();
                        loadInterviews(applications.get(0).getId());
                    }
                }),
                error -> root.getChildren().add(new Label("Failed to load applications: " + error.getMessage()))
        );

        return root;
    }

    private void loadInterviews(Long applicationId) {
        UiUtils.runAsync(
                () -> interviewService.getByApplication(applicationId),
                interviews -> javafx.application.Platform.runLater(() -> table.getItems().setAll(interviews)),
                error -> UiUtils.showError("Failed to load interviews: " + error.getMessage())
        );
    }
}