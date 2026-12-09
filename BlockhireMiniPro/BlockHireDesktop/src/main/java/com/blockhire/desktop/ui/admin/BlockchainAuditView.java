package com.blockhire.desktop.ui.admin;

import com.blockhire.desktop.service.AdminDataAggregator;
import com.blockhire.desktop.service.BlockchainService;
import com.blockhire.desktop.ui.admin.model.AdminAuditRow;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class BlockchainAuditView {

    private final AdminDataAggregator aggregator = new AdminDataAggregator();
    private final BlockchainService blockchainService = new BlockchainService();
    private final VBox root = new VBox(16);
    private TableView<AdminAuditRow> table;

    public Node build() {
        Label heading = new Label("Blockchain Audit Trail");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        Label note = new Label("Document rows come from resume/certificate uploads. Recruitment event rows "
                + "only appear when explicitly recorded via the blockchain event API.");
        note.setStyle("-fx-font-size: 12px; -fx-text-fill: #888888;");
        note.setWrapText(true);

        buildTable();

        root.getChildren().setAll(heading, note, table);
        loadAudit();

        return root;
    }

    private void buildTable() {
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<AdminAuditRow, String> txCol = new TableColumn<>("Transaction Hash");
        txCol.setCellValueFactory(new PropertyValueFactory<>("transactionHash"));

        TableColumn<AdminAuditRow, String> eventCol = new TableColumn<>("Event");
        eventCol.setCellValueFactory(new PropertyValueFactory<>("eventType"));

        TableColumn<AdminAuditRow, String> subjectCol = new TableColumn<>("Student / Application");
        subjectCol.setCellValueFactory(new PropertyValueFactory<>("subject"));

        TableColumn<AdminAuditRow, String> timestampCol = new TableColumn<>("Timestamp");
        timestampCol.setCellValueFactory(new PropertyValueFactory<>("timestamp"));

        TableColumn<AdminAuditRow, Void> statusCol = new TableColumn<>("Verification Status");
        statusCol.setCellFactory(col -> new VerificationCell());

        table.getColumns().add(txCol);
        table.getColumns().add(eventCol);
        table.getColumns().add(subjectCol);
        table.getColumns().add(timestampCol);
        table.getColumns().add(statusCol);
    }

    private class VerificationCell extends TableCell<AdminAuditRow, Void> {
        private final Label statusLabel = new Label();
        private final Button verifyButton = new Button("Verify");
        private final HBox box = new HBox(10, statusLabel, verifyButton);

        VerificationCell() {
            verifyButton.setOnAction(e -> {
                AdminAuditRow row = getTableView().getItems().get(getIndex());
                verifyButton.setDisable(true);
                UiUtils.runAsync(
                        () -> blockchainService.verifyDocument(row.getStudentId(), row.getDocumentType(), row.getDocumentHash()),
                        response -> {
                            verifyButton.setDisable(false);
                            statusLabel.setStyle(response.isVerified() ? "-fx-text-fill: #2e7d32;" : "-fx-text-fill: #c0392b;");
                            statusLabel.setText(response.isVerified() ? "✓ Verified live" : "✗ Not found on chain");
                        },
                        error -> {
                            verifyButton.setDisable(false);
                            UiUtils.showError("Verification failed: " + error.getMessage());
                        }
                );
            });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            if (empty) {
                setGraphic(null);
                return;
            }
            AdminAuditRow row = getTableView().getItems().get(getIndex());
            statusLabel.setStyle(row.isVerifiable() && row.getTransactionHash().startsWith("Not") == false
                    ? "-fx-text-fill: #2e7d32;" : "-fx-text-fill: #888888;");
            statusLabel.setText(row.getVerificationStatus());
            verifyButton.setDisable(!row.isVerifiable());
            setGraphic(box);
        }
    }

    private void loadAudit() {
        UiUtils.runAsync(
                aggregator::getAuditRows,
                rows -> javafx.application.Platform.runLater(() -> table.getItems().setAll(rows)),
                error -> UiUtils.showError("Failed to load audit trail: " + error.getMessage())
        );
    }
}