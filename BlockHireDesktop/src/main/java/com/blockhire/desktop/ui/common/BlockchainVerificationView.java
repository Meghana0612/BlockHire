package com.blockhire.desktop.ui.common;

import com.blockhire.desktop.model.DocumentDTO;
import com.blockhire.desktop.model.DocumentVerifyResponse;
import com.blockhire.desktop.model.StudentDTO;
import com.blockhire.desktop.service.BlockchainService;
import com.blockhire.desktop.service.StudentService;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.io.File;
import java.util.List;

/**
 * Canonical blockchain document verification screen.
 *
 * Two usage modes:
 * - new BlockchainVerificationView(): full mode with a student selector,
 *   for use by Admin/Company/anyone auditing any student's documents.
 * - new BlockchainVerificationView(studentId): locked mode for a
 *   student checking their own documents — selector is hidden and the
 *   student is fixed to their own profile.
 *
 * This screen never claims a verification result it hasn't actually
 * computed: the "current file" hash is calculated locally on this
 * machine (ClientHashUtil), and the blockchain confirmation is a live
 * call to the smart contract (BlockchainService.verifyDocument), not a
 * cached flag. If blockchain recording was disabled when the document
 * was uploaded, this screen says so plainly rather than reporting a
 * false VERIFIED.
 */
public class BlockchainVerificationView {

    private final StudentService studentService = new StudentService();
    private final BlockchainService blockchainService = new BlockchainService();

    private final Long lockedStudentId; // null => full selector mode
    private final VBox root = new VBox(20);

    // Widgets that get updated as the workflow progresses.
    private ComboBox<StudentDTO> studentBox;
    private ComboBox<String> documentTypeBox;
    private Button retrieveButton;

    private Label studentIdValue;
    private Label documentTypeValue;
    private Label ipfsCidValue;
    private Label sha256Value;
    private Label txHashValue;
    private Label timestampValue;

    private Label currentFileLabel;
    private Label currentHashValue;
    private Button chooseFileButton;
    private Button compareButton;

    private Label resultLabel;
    private Label resultExplanation;

    // State captured after "Retrieve Blockchain Record"
    private Long selectedStudentId;
    private String selectedDocumentType;
    private DocumentDTO retrievedDocument;
    private Boolean chainConfirmed; // null until checked

    // State captured after "Select Current Document"
    private String currentComputedHash;

    public BlockchainVerificationView() {
        this.lockedStudentId = null;
    }

    public BlockchainVerificationView(Long lockedStudentId) {
        this.lockedStudentId = lockedStudentId;
    }

    public Node build() {
        Label heading = new Label("Blockchain Document Verification");
        heading.setFont(Font.font("System", FontWeight.BOLD, 20));
        heading.setStyle("-fx-text-fill: #1a2340;");

        VBox explanation = buildExplanationPanel();
        VBox selectionSection = buildSelectionSection();
        VBox recordSection = buildRecordSection();
        VBox currentFileSection = buildCurrentFileSection();
        VBox resultSection = buildResultSection();

        ScrollPane scrollPane = new ScrollPane(
                new VBox(20, heading, explanation, selectionSection, recordSection, currentFileSection, resultSection));
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");

        root.getChildren().setAll(scrollPane);

        if (lockedStudentId != null) {
            selectedStudentId = lockedStudentId;
        } else {
            loadStudents();
        }

        return root;
    }

    // ==================================================================
    // Explanation panel — written for a non-technical demo audience
    // ==================================================================

    private VBox buildExplanationPanel() {
        Label title = new Label("How this works");
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        Label body = new Label(
                "When a document (resume or certificate) is uploaded, the system computes a unique "
                        + "digital fingerprint of that exact file, called a SHA-256 hash. Even a single "
                        + "changed character produces a completely different fingerprint. That fingerprint, "
                        + "along with the document's storage location (IPFS CID), is recorded on the "
                        + "blockchain — a record that cannot be silently edited afterward.\n\n"
                        + "To verify a document later, this screen recomputes the fingerprint of the file "
                        + "you provide right now, and compares it against the fingerprint that was recorded "
                        + "at upload time. It also asks the blockchain directly whether that original "
                        + "fingerprint was really recorded on-chain. Both checks must pass for a document "
                        + "to be shown as fully VERIFIED."
        );
        body.setWrapText(true);
        body.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        VBox box = new VBox(8, title, body);
        box.setPadding(new Insets(16));
        box.setStyle("-fx-background-color: #eef1f7; -fx-background-radius: 6;");
        return box;
    }

    // ==================================================================
    // Step 1 & 2: Select student + document type
    // ==================================================================

    private VBox buildSelectionSection() {
        Label sectionTitle = new Label("1. Select Student and Document Type");
        sectionTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);

        if (lockedStudentId == null) {
            studentBox = new ComboBox<>();
            studentBox.setPromptText("Select a student");
            studentBox.setMaxWidth(400);
            studentBox.setConverter(new StringConverter<>() {
                @Override
                public String toString(StudentDTO s) {
                    return s == null ? "" : s.getFullName() + " (" + s.getRollNumber() + ")";
                }

                @Override
                public StudentDTO fromString(String string) {
                    return null;
                }
            });
            studentBox.setOnAction(e -> {
                StudentDTO selected = studentBox.getValue();
                selectedStudentId = selected != null ? selected.getId() : null;
                resetDownstreamState();
            });

            Label l1 = new Label("Student:");
            l1.setStyle("-fx-font-weight: bold; -fx-text-fill: #555555;");
            grid.add(l1, 0, 0);
            grid.add(studentBox, 1, 0);
        } else {
            Label l1 = new Label("Student:");
            l1.setStyle("-fx-font-weight: bold; -fx-text-fill: #555555;");
            Label fixedLabel = new Label("Viewing your own documents (Student ID: " + lockedStudentId + ")");
            grid.add(l1, 0, 0);
            grid.add(fixedLabel, 1, 0);
        }

        documentTypeBox = new ComboBox<>();
        documentTypeBox.getItems().addAll("RESUME", "CERTIFICATE");
        documentTypeBox.setPromptText("Select document type");
        documentTypeBox.setOnAction(e -> resetDownstreamState());

        Label l2 = new Label("Document Type:");
        l2.setStyle("-fx-font-weight: bold; -fx-text-fill: #555555;");
        grid.add(l2, 0, 1);
        grid.add(documentTypeBox, 1, 1);

        retrieveButton = new Button("Retrieve Blockchain Record");
        retrieveButton.setStyle("-fx-background-color: #1a2340; -fx-text-fill: white; -fx-padding: 8 18;");
        retrieveButton.setOnAction(e -> retrieveRecord());

        VBox box = sectionContainer();
        box.getChildren().addAll(sectionTitle, grid, retrieveButton);
        return box;
    }

    private void loadStudents() {
        UiUtils.runAsync(
                studentService::getAll,
                students -> javafx.application.Platform.runLater(() -> studentBox.getItems().setAll(students)),
                error -> UiUtils.showError("Failed to load students: " + error.getMessage())
        );
    }

    // ==================================================================
    // Step 3-5: Retrieve stored hash / IPFS CID / blockchain record
    // ==================================================================

    private VBox buildRecordSection() {
        Label sectionTitle = new Label("2. Stored Record (from upload)");
        sectionTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);

        studentIdValue = valueLabel("—");
        documentTypeValue = valueLabel("—");
        ipfsCidValue = valueLabel("—");
        sha256Value = valueLabel("—");
        txHashValue = valueLabel("—");
        timestampValue = valueLabel("—");

        addInfoRow(grid, 0, "Student ID", studentIdValue);
        addInfoRow(grid, 1, "Document Type", documentTypeValue);
        addInfoRow(grid, 2, "IPFS CID", ipfsCidValue);
        addInfoRow(grid, 3, "SHA-256 Hash (stored)", sha256Value);
        addInfoRow(grid, 4, "Blockchain Transaction Hash", txHashValue);
        addInfoRow(grid, 5, "Blockchain Timestamp (recorded at upload)", timestampValue);

        VBox box = sectionContainer();
        box.getChildren().addAll(sectionTitle, grid);
        return box;
    }

    private void retrieveRecord() {
        if (selectedStudentId == null) {
            UiUtils.showError("Please select a student first.");
            return;
        }
        String documentType = documentTypeBox.getValue();
        if (documentType == null) {
            UiUtils.showError("Please select a document type first.");
            return;
        }

        resetDownstreamState();
        selectedDocumentType = documentType;
        retrieveButton.setDisable(true);

        UiUtils.runAsync(
                () -> documentType.equals("RESUME")
                        ? studentService.getResume(selectedStudentId)
                        : studentService.getCertificate(selectedStudentId),
                this::onRecordRetrieved,
                error -> {
                    retrieveButton.setDisable(false);
                    UiUtils.showError("No " + documentType.toLowerCase() + " found for this student: " + error.getMessage());
                }
        );
    }

    private void onRecordRetrieved(DocumentDTO doc) {
        retrievedDocument = doc;

        javafx.application.Platform.runLater(() -> {
            retrieveButton.setDisable(false);
            studentIdValue.setText(String.valueOf(selectedStudentId));
            documentTypeValue.setText(selectedDocumentType);
            ipfsCidValue.setText(doc.getIpfsCid() != null ? doc.getIpfsCid() : "Not stored on IPFS");
            sha256Value.setText(doc.getFileHash() != null ? doc.getFileHash() : "No hash on record");
            txHashValue.setText(doc.getBlockchainTxHash() != null ? doc.getBlockchainTxHash() : "Not recorded on blockchain");
            timestampValue.setText(doc.getUploadedAt() != null ? doc.getUploadedAt().toString() : "Unknown");

            chooseFileButton.setDisable(doc.getFileHash() == null);
            updateResult();
        });

        // Independently confirm with the live chain whether the stored
        // hash was actually recorded — not just trusting the DB's copy.
        if (doc.getFileHash() != null) {
            UiUtils.runAsync(
                    () -> blockchainService.verifyDocument(selectedStudentId, selectedDocumentType, doc.getFileHash()),
                    (DocumentVerifyResponse response) -> {
                        chainConfirmed = response.isVerified();
                        updateResult();
                    },
                    error -> {
                        chainConfirmed = null; // couldn't reach the chain — treat as unknown, not "failed"
                        javafx.application.Platform.runLater(() ->
                                txHashValue.setText(txHashValue.getText() + "  (live check failed: " + error.getMessage() + ")"));
                        updateResult();
                    }
            );
        }
    }

    // ==================================================================
    // Step 6-7: Select current document + compute its hash locally
    // ==================================================================

    private VBox buildCurrentFileSection() {
        Label sectionTitle = new Label("3. Provide the Current Document to Check");
        sectionTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        currentFileLabel = new Label("No file selected.");
        currentFileLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        currentHashValue = valueLabel("—");

        chooseFileButton = new Button("Choose Current PDF File");
        chooseFileButton.setDisable(true);
        chooseFileButton.setOnAction(e -> chooseCurrentFile());

        compareButton = new Button("Compare Hashes");
        compareButton.setStyle("-fx-background-color: #1a2340; -fx-text-fill: white; -fx-padding: 8 18;");
        compareButton.setDisable(true);
        compareButton.setOnAction(e -> updateResult());

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);
        addInfoRow(grid, 0, "Current File's SHA-256 Hash", currentHashValue);

        HBox buttonRow = new HBox(10, chooseFileButton, compareButton);

        VBox box = sectionContainer();
        box.getChildren().addAll(sectionTitle, currentFileLabel, grid, buttonRow);
        return box;
    }

    private void chooseCurrentFile() {
        Window window = root.getScene() != null ? root.getScene().getWindow() : null;
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select the current document to verify");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File selected = chooser.showOpenDialog(window);
        if (selected == null) {
            return;
        }

        currentFileLabel.setText("Selected: " + selected.getAbsolutePath());
        currentHashValue.setText("Computing...");
        compareButton.setDisable(true);

        UiUtils.runAsync(
                () -> {
                    try {
                        return ClientHashUtil.sha256Hex(selected.toPath());
                    } catch (java.io.IOException e) {
                        throw new RuntimeException("Failed to read selected file", e);
                    }
                },
                hash -> {
                    currentComputedHash = hash;
                    javafx.application.Platform.runLater(() -> {
                        currentHashValue.setText(hash);
                        compareButton.setDisable(false);
                    });
                    updateResult();
                },
                error -> UiUtils.showError(
                        "Failed to read/hash the selected file: " +
                                (error.getCause() != null ? error.getCause().getMessage() : error.getMessage())
                )
        );
    }

    // ==================================================================
    // Step 8-9: Compare and display the honest, combined result
    // ==================================================================

    private VBox buildResultSection() {
        Label sectionTitle = new Label("4. Verification Result");
        sectionTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        resultLabel = new Label("Awaiting record retrieval and document selection...");
        resultLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        resultLabel.setStyle("-fx-text-fill: #888888;");

        resultExplanation = new Label();
        resultExplanation.setWrapText(true);
        resultExplanation.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        VBox box = sectionContainer();
        box.getChildren().addAll(sectionTitle, resultLabel, resultExplanation);
        return box;
    }

    /**
     * The single place that decides what to tell the user. Every branch
     * here corresponds to a real, distinct state — nothing is guessed or
     * defaulted to "pass".
     */
    private void updateResult() {
        javafx.application.Platform.runLater(() -> {
            if (retrievedDocument == null) {
                setResult("Awaiting record retrieval...", "#888888",
                        "Retrieve the blockchain record first.");
                return;
            }
            if (retrievedDocument.getFileHash() == null) {
                setResult("VERIFICATION NOT POSSIBLE", "#888888",
                        "This document has no stored hash on record — it may have been uploaded before hashing was enabled.");
                return;
            }
            if (currentComputedHash == null) {
                setResult("Awaiting current document...", "#888888",
                        "Stored record retrieved. Now choose the current file to check it against.");
                return;
            }

            boolean hashesMatch = currentComputedHash.equalsIgnoreCase(retrievedDocument.getFileHash());

            if (!hashesMatch) {
                setResult("DOCUMENT MODIFIED / VERIFICATION FAILED", "#c0392b",
                        "The fingerprint of the file you provided does NOT match the fingerprint recorded at "
                                + "upload time. This means the file has been changed, or this is not the original "
                                + "document. This result does not depend on the blockchain — a fingerprint "
                                + "mismatch alone is sufficient to fail verification.");
                return;
            }

            if (Boolean.TRUE.equals(chainConfirmed)) {
                setResult("VERIFIED", "#2e7d32",
                        "The current file's fingerprint matches the one recorded at upload, AND the blockchain "
                                + "independently confirms that fingerprint was recorded on-chain. This document "
                                + "is provably unaltered since upload.");
            } else if (Boolean.FALSE.equals(chainConfirmed)) {
                setResult("HASH MATCHES — NOT CONFIRMED ON BLOCKCHAIN", "#e0a800",
                        "The current file's fingerprint matches the stored record, but the blockchain does not "
                                + "have a matching record for this hash. This can happen if blockchain recording "
                                + "was not enabled when the document was uploaded. The file integrity check "
                                + "passes, but blockchain-backed proof is not currently available for it.");
            } else {
                setResult("HASH MATCHES — BLOCKCHAIN STATUS UNKNOWN", "#e0a800",
                        "The current file's fingerprint matches the stored record, but the live blockchain check "
                                + "could not be completed (see the message next to the transaction hash above). "
                                + "Try again once connectivity to the blockchain node is restored.");
            }
        });
    }

    private void setResult(String text, String color, String explanation) {
        resultLabel.setText(text);
        resultLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 18px; -fx-font-weight: bold;");
        resultExplanation.setText(explanation);
    }

    private void resetDownstreamState() {
        retrievedDocument = null;
        chainConfirmed = null;
        currentComputedHash = null;
        studentIdValue.setText("—");
        documentTypeValue.setText("—");
        ipfsCidValue.setText("—");
        sha256Value.setText("—");
        txHashValue.setText("—");
        timestampValue.setText("—");
        currentFileLabel.setText("No file selected.");
        currentHashValue.setText("—");
        chooseFileButton.setDisable(true);
        compareButton.setDisable(true);
        updateResult();
    }

    // ---------- small helpers ----------

    private VBox sectionContainer() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(18));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 6; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        return box;
    }

    private Label valueLabel(String initial) {
        Label l = new Label(initial);
        l.setWrapText(true);
        l.setStyle("-fx-font-size: 12px;");
        return l;
    }

    private void addInfoRow(GridPane grid, int row, String label, Label valueLabel) {
        Label l = new Label(label + ":");
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #555555;");
        grid.add(l, 0, row);
        grid.add(valueLabel, 1, row);
    }
}