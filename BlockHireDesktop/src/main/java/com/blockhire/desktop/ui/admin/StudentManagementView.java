package com.blockhire.desktop.ui.admin;

import com.blockhire.desktop.model.JobApplicationDTO;
import com.blockhire.desktop.model.StudentDTO;
import com.blockhire.desktop.service.ApplicationService;
import com.blockhire.desktop.service.StudentService;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class StudentManagementView {

    private final StudentService studentService = new StudentService();
    private final ApplicationService applicationService = new ApplicationService();
    private final VBox root = new VBox(16);

    /** Table-friendly wrapper adding a computed placement Status column. */
    public static class StudentStatusRow {
        private final StudentDTO student;
        private final String status;

        StudentStatusRow(StudentDTO student, String status) {
            this.student = student;
            this.status = status;
        }

        public Long getId() { return student.getId(); }
        public String getFullName() { return student.getFullName(); }
        public String getRollNumber() { return student.getRollNumber(); }
        public String getBranch() { return student.getBranch(); }
        public Double getCgpa() { return student.getCgpa(); }
        public Integer getBacklogs() { return student.getBacklogs(); }
        public String getStatus() { return status; }
    }

    public Node build() {
        Label heading = new Label("All Students");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        Label note = new Label("Read-only view. Students edit their own profile from the Student Dashboard.");
        note.setStyle("-fx-font-size: 12px; -fx-text-fill: #888888;");

        TableView<StudentStatusRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<StudentStatusRow, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<StudentStatusRow, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        TableColumn<StudentStatusRow, String> rollCol = new TableColumn<>("Roll Number");
        rollCol.setCellValueFactory(new PropertyValueFactory<>("rollNumber"));

        TableColumn<StudentStatusRow, String> branchCol = new TableColumn<>("Branch");
        branchCol.setCellValueFactory(new PropertyValueFactory<>("branch"));

        TableColumn<StudentStatusRow, Double> cgpaCol = new TableColumn<>("CGPA");
        cgpaCol.setCellValueFactory(new PropertyValueFactory<>("cgpa"));

        TableColumn<StudentStatusRow, Integer> backlogsCol = new TableColumn<>("Backlogs");
        backlogsCol.setCellValueFactory(new PropertyValueFactory<>("backlogs"));

        TableColumn<StudentStatusRow, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().add(idCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(rollCol);
        table.getColumns().add(branchCol);
        table.getColumns().add(cgpaCol);
        table.getColumns().add(backlogsCol);
        table.getColumns().add(statusCol);

        root.getChildren().setAll(heading, note, table);

        UiUtils.runAsync(
                () -> {
                    List<StudentDTO> students = studentService.getAll();
                    List<JobApplicationDTO> applications = applicationService.getAll();
                    Set<Long> placedStudentIds = applications.stream()
                            .filter(a -> "HIRED".equals(a.getStatus()))
                            .map(JobApplicationDTO::getStudentId)
                            .collect(Collectors.toSet());

                    return students.stream()
                            .map(s -> new StudentStatusRow(s, placedStudentIds.contains(s.getId()) ? "Placed" : "Not Placed"))
                            .collect(Collectors.toList());
                },
                rows -> javafx.application.Platform.runLater(() -> table.getItems().setAll(rows)),
                error -> root.getChildren().add(new Label("Failed to load students: " + error.getMessage()))
        );

        return root;
    }
}