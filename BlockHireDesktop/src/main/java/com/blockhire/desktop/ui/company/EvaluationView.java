package com.blockhire.desktop.ui.company;

import com.blockhire.desktop.service.CompanyDataAggregator;
import com.blockhire.desktop.ui.common.UiUtils;
import com.blockhire.desktop.ui.company.model.EvaluationRow;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

public class EvaluationView {

    private final CompanyDataAggregator aggregator = new CompanyDataAggregator();
    private final Long companyId;
    private final VBox root = new VBox(16);

    public EvaluationView(Long companyId) {
        this.companyId = companyId;
    }

    public Node build() {
        Label heading = new Label("Candidate Evaluations");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        Label note = new Label("To evaluate a candidate, use the \"Evaluate\" action on the Applicants screen.");
        note.setStyle("-fx-font-size: 12px; -fx-text-fill: #888888;");

        TableView<EvaluationRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<EvaluationRow, String> candidateCol = new TableColumn<>("Candidate");
        candidateCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("candidateName"));

        TableColumn<EvaluationRow, Double> techCol = new TableColumn<>("Technical Score");
        techCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("technicalScore"));

        TableColumn<EvaluationRow, Double> commCol = new TableColumn<>("Communication Score");
        commCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("communicationScore"));

        TableColumn<EvaluationRow, Double> overallCol = new TableColumn<>("Overall Score");
        overallCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("overallScore"));

        TableColumn<EvaluationRow, String> remarksCol = new TableColumn<>("Remarks");
        remarksCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("remarks"));

        TableColumn<EvaluationRow, String> recCol = new TableColumn<>("Recommendation");
        recCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("recommendation"));

        table.getColumns().add(candidateCol);
        table.getColumns().add(techCol);
        table.getColumns().add(commCol);
        table.getColumns().add(overallCol);
        table.getColumns().add(remarksCol);
        table.getColumns().add(recCol);

        root.getChildren().setAll(heading, note, table);

        if (companyId != null) {
            UiUtils.runAsync(
                    () -> aggregator.getAllEvaluations(companyId),
                    rows -> javafx.application.Platform.runLater(() -> table.getItems().setAll(rows)),
                    error -> UiUtils.showError("Failed to load evaluations: " + error.getMessage())
            );
        }

        return root;
    }
}