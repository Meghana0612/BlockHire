package com.blockhire.desktop.ui.company;

import com.blockhire.desktop.model.DocumentDTO;
import com.blockhire.desktop.model.DocumentVerifyResponse;
import com.blockhire.desktop.service.BlockchainService;
import com.blockhire.desktop.service.CompanyDataAggregator;
import com.blockhire.desktop.service.StudentService;
import com.blockhire.desktop.ui.common.UiUtils;
import com.blockhire.desktop.ui.company.model.ApplicantRow;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class CompanyDocumentVerificationView {

    private final CompanyDataAggregator aggregator = new CompanyDataAggregator();
    private final StudentService studentService = new StudentService();
    private final BlockchainService blockchainService = new BlockchainService();
    private final Long companyId;
    private final VBox root = new VBox(20);

    public CompanyDocumentVerificationView(Long companyId) {
        this.companyId = companyId;
    }

    public Node build() {
        Label heading = new Label("Document Verification");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        ComboBox<ApplicantRow> applicantBox = new ComboBox<>();
        applicantBox.setPromptText("Select an applicant");
        applicantBox.setMaxWidth(500);
        applicantBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(ApplicantRow row) {
                return row == null ? "" : row.getStudentName() + " — " + row.getJobRole();
            }

            @Override
            public ApplicantRow fromString(String string) { return null; }
        });

        VBox resumeSection = section();
        VBox certificateSection = section();
        resumeSection.getChildren().add(new Label("Select an applicant above to check their resume."));
        certificateSection.getChildren().add(new Label("Select an applicant above to check their certificate."));

        applicantBox.setOnAction(e -> {
            ApplicantRow row = applicantBox.getValue();
            if (row != null) {
                checkDocument(row.getStudentId(), "RESUME", "Resume", resumeSection);
                checkDocument(row.getStudentId(), "CERTIFICATE", "Certificate", certificateSection);
            }
        });

        root.getChildren().setAll(heading, applicantBox, resumeSection, certificateSection);

        if (companyId != null) {
            UiUtils.runAsync(
                    () -> aggregator.getAllApplicants(companyId),
                    rows -> javafx.application.Platform.runLater(() -> applicantBox.getItems().setAll(rows)),
                    error -> UiUtils.showError("Failed to load applicants: " + error.getMessage())
            );
        }

        return root;
    }

    private VBox section() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(18));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 6; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        return box;
    }

    private void checkDocument(Long studentId, String documentType, String niceLabel, VBox section) {
        section.getChildren().setAll(new Label("Loading " + niceLabel.toLowerCase() + "..."));

        UiUtils.runAsync(
                () -> documentType.equals("RESUME") ? studentService.getResume(studentId) : studentService.getCertificate(studentId),
                doc -> renderDocument(niceLabel, documentType, doc, section),
                error -> javafx.application.Platform.runLater(() ->
                        section.getChildren().setAll(new Label(niceLabel + ": not uploaded.")))
        );
    }

    private void renderDocument(String niceLabel, String documentType, DocumentDTO doc, VBox section) {
        javafx.application.Platform.runLater(() -> {
            Label title = new Label(niceLabel);
            title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

            Label hashLabel = new Label("SHA-256 hash: " + doc.getFileHash());
            hashLabel.setWrapText(true);
            hashLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

            Label resultLabel = new Label();
            resultLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

            Button verifyButton = new Button("Verify on Blockchain");
            verifyButton.setStyle("-fx-background-color: #1a2340; -fx-text-fill: white; -fx-padding: 6 14;");
            verifyButton.setOnAction(e -> {
                if (doc.getFileHash() == null) {
                    resultLabel.setText("No hash available to verify.");
                    return;
                }
                verifyButton.setDisable(true);
                resultLabel.setText("Checking...");
                UiUtils.runAsync(
                        () -> blockchainService.verifyDocument(doc.getStudentId(), documentType, doc.getFileHash()),
                        (DocumentVerifyResponse response) -> {
                            verifyButton.setDisable(false);
                            renderResult(response, resultLabel);
                        },
                        error -> {
                            verifyButton.setDisable(false);
                            resultLabel.setStyle("-fx-text-fill: #c0392b;");
                            resultLabel.setText(error.getMessage());
                        }
                );
            });

            section.getChildren().setAll(title, hashLabel, verifyButton, resultLabel);
        });
    }

    private void renderResult(DocumentVerifyResponse response, Label resultLabel) {
        javafx.application.Platform.runLater(() -> {
            if (response.isVerified()) {
                resultLabel.setStyle("-fx-text-fill: #2e7d32;");
                resultLabel.setText("✓ Verified on blockchain.");
            } else {
                resultLabel.setStyle("-fx-text-fill: #c0392b;");
                resultLabel.setText("✗ Not verified on blockchain.");
            }
        });
    }
}