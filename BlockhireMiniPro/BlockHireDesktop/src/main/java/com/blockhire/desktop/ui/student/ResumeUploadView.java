package com.blockhire.desktop.ui.student;

import com.blockhire.desktop.model.DocumentDTO;
import com.blockhire.desktop.service.ApiException;
import com.blockhire.desktop.service.StudentService;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;

public class ResumeUploadView {

    private final StudentService studentService = new StudentService();
    private final Long studentId;
    private final VBox root = new VBox(24);

    private final VBox resumeSection = new VBox(10);
    private final VBox certificateSection = new VBox(10);

    public ResumeUploadView(Long studentId) {
        this.studentId = studentId;
    }

    public Node build() {
        Label heading = new Label("Documents");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        styleSection(resumeSection);
        styleSection(certificateSection);

        root.getChildren().setAll(heading, resumeSection, certificateSection);

        loadDocument("RESUME", resumeSection);
        loadDocument("CERTIFICATE", certificateSection);

        return root;
    }

    private void styleSection(VBox section) {
        section.setPadding(new Insets(18));
        section.setStyle("-fx-background-color: white; -fx-background-radius: 6; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
    }

    private void loadDocument(String documentType, VBox section) {
        section.getChildren().setAll(new Label("Loading " + documentType.toLowerCase() + " status..."));

        UiUtils.runAsync(
                () -> documentType.equals("RESUME")
                        ? studentService.getResume(studentId)
                        : studentService.getCertificate(studentId),
                doc -> renderSection(documentType, section, doc),
                error -> renderSection(documentType, section, null)
        );
    }

    private void renderSection(String documentType, VBox section, DocumentDTO doc) {
        javafx.application.Platform.runLater(() -> {
            String niceLabel = documentType.equals("RESUME") ? "Resume" : "Certificate";

            Label title = new Label(niceLabel);
            title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

            VBox details = new VBox(4);
            if (doc == null) {
                details.getChildren().add(new Label("No " + niceLabel.toLowerCase() + " uploaded yet."));
            } else {
                details.getChildren().addAll(
                        infoLine("File name", doc.getFileName()),
                        infoLine("SHA-256 hash", doc.getFileHash()),
                        infoLine("IPFS CID", doc.getIpfsCid() != null ? doc.getIpfsCid() : "Not stored on IPFS"),
                        infoLine("Blockchain Tx Hash", doc.getBlockchainTxHash() != null
                                ? doc.getBlockchainTxHash() : "Not recorded on blockchain")
                );
            }

            Button chooseButton = new Button("Choose PDF and Upload");
            chooseButton.setStyle("-fx-background-color: #1a2340; -fx-text-fill: white; -fx-padding: 8 16;");

            Label statusLabel = new Label();
            statusLabel.setWrapText(true);

            chooseButton.setOnAction(e -> {
                Window window = chooseButton.getScene().getWindow();
                FileChooser chooser = new FileChooser();
                chooser.setTitle("Select " + niceLabel + " PDF");
                chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
                File selected = chooser.showOpenDialog(window);
                if (selected != null) {
                    uploadFile(documentType, selected, section, chooseButton, statusLabel);
                }
            });

            HBox actionRow = new HBox(12, chooseButton);

            section.getChildren().setAll(title, details, actionRow, statusLabel);
        });
    }

    private void uploadFile(String documentType, File file, VBox section, Button chooseButton, Label statusLabel) {
        statusLabel.setStyle("-fx-text-fill: #555555;");
        statusLabel.setText("Uploading and recording on blockchain — this may take a few seconds...");
        chooseButton.setDisable(true);

        UiUtils.runAsync(
                () -> documentType.equals("RESUME")
                        ? studentService.uploadResume(studentId, file)
                        : studentService.uploadCertificate(studentId, file),
                doc -> {
                    chooseButton.setDisable(false);
                    renderSection(documentType, section, doc);
                    UiUtils.showInfo(documentType + " uploaded successfully.");
                },
                error -> {
                    chooseButton.setDisable(false);
                    String message = error instanceof ApiException ? error.getMessage() : "Upload failed.";
                    statusLabel.setStyle("-fx-text-fill: #c0392b;");
                    statusLabel.setText(message);
                }
        );
    }

    private Label infoLine(String label, String value) {
        Label l = new Label(label + ": " + value);
        l.setStyle("-fx-text-fill: #555555; -fx-font-size: 12px;");
        l.setWrapText(true);
        return l;
    }
}