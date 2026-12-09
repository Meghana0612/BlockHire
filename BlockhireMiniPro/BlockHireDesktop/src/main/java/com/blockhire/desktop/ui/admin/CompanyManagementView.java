package com.blockhire.desktop.ui.admin;

import com.blockhire.desktop.model.CompanyCreateRequest;
import com.blockhire.desktop.model.CompanyDTO;
import com.blockhire.desktop.model.CompanyUpdateRequest;
import com.blockhire.desktop.service.AdminDataAggregator;
import com.blockhire.desktop.service.CompanyService;
import com.blockhire.desktop.ui.admin.model.CompanyRow;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class CompanyManagementView {

    private final AdminDataAggregator aggregator = new AdminDataAggregator();
    private final CompanyService companyService = new CompanyService();
    private final VBox root = new VBox(20);
    private TableView<CompanyRow> table;

    private TextField userIdField;
    private TextField nameField;
    private TextField industryField;
    private TextField locationField;
    private TextField websiteField;
    private Button saveButton;
    private Label formStatusLabel;
    private Long editingCompanyId = null;

    public Node build() {
        Label heading = new Label("Manage Companies");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        VBox formSection = buildForm();
        buildTable();

        root.getChildren().setAll(heading, formSection, table);
        loadCompanies();

        return root;
    }

    private VBox buildForm() {
        userIdField = new TextField();
        userIdField.setPromptText("Required only when creating a new company profile");
        nameField = new TextField();
        industryField = new TextField();
        locationField = new TextField();
        websiteField = new TextField();

        formStatusLabel = new Label();
        formStatusLabel.setWrapText(true);

        saveButton = new Button("Create Company");
        saveButton.setStyle("-fx-background-color: #1a2340; -fx-text-fill: white; -fx-padding: 8 20;");
        saveButton.setOnAction(e -> saveCompany());

        Button clearButton = new Button("Clear / New");
        clearButton.setOnAction(e -> resetForm());

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        addFormRow(grid, 0, "User ID (new only)", userIdField);
        addFormRow(grid, 1, "Company Name", nameField);
        addFormRow(grid, 2, "Industry", industryField);
        addFormRow(grid, 3, "Location", locationField);
        addFormRow(grid, 4, "Website", websiteField);

        HBox buttonRow = new HBox(10, saveButton, clearButton);

        VBox formBox = new VBox(10, grid, buttonRow, formStatusLabel);
        formBox.setStyle("-fx-background-color: white; -fx-background-radius: 6; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        return formBox;
    }

    private void buildTable() {
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<CompanyRow, String> nameCol = new TableColumn<>("Company");
        nameCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("companyName"));

        TableColumn<CompanyRow, String> hrCol = new TableColumn<>("HR");
        hrCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("hr"));

        TableColumn<CompanyRow, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("email"));

        TableColumn<CompanyRow, String> locationCol = new TableColumn<>("Location");
        locationCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("location"));

        TableColumn<CompanyRow, String> packageCol = new TableColumn<>("Package");
        packageCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("packageRange"));

        TableColumn<CompanyRow, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setCellFactory(col -> new ActionCell());

        table.getColumns().add(nameCol);
        table.getColumns().add(hrCol);
        table.getColumns().add(emailCol);
        table.getColumns().add(locationCol);
        table.getColumns().add(packageCol);
        table.getColumns().add(actionCol);
    }

    private class ActionCell extends TableCell<CompanyRow, Void> {
        private final Button editButton = new Button("Edit");
        private final Button deleteButton = new Button("Delete");
        private final HBox box = new HBox(8, editButton, deleteButton);

        ActionCell() {
            editButton.setOnAction(e -> loadIntoForm(getTableView().getItems().get(getIndex()).getCompany()));
            deleteButton.setOnAction(e -> UiUtils.showConfirm(
                    "Delete this company? This will also remove its job drives.",
                    () -> deleteCompany(getTableView().getItems().get(getIndex()).getCompany())));
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : box);
        }
    }

    private void loadCompanies() {
        UiUtils.runAsync(
                aggregator::getCompanyRows,
                rows -> javafx.application.Platform.runLater(() -> table.getItems().setAll(rows)),
                error -> UiUtils.showError("Failed to load companies: " + error.getMessage())
        );
    }

    private void loadIntoForm(CompanyDTO company) {
        editingCompanyId = company.getId();
        userIdField.setDisable(true);
        nameField.setText(company.getCompanyName());
        industryField.setText(nullSafe(company.getIndustry()));
        locationField.setText(nullSafe(company.getLocation()));
        websiteField.setText(nullSafe(company.getWebsite()));
        saveButton.setText("Update Company");
        formStatusLabel.setText("");
    }

    private void resetForm() {
        editingCompanyId = null;
        userIdField.setDisable(false);
        userIdField.clear();
        nameField.clear();
        industryField.clear();
        locationField.clear();
        websiteField.clear();
        saveButton.setText("Create Company");
        formStatusLabel.setText("");
    }

    private void saveCompany() {
        formStatusLabel.setStyle("-fx-text-fill: #c0392b;");

        if (nameField.getText().isBlank()) {
            formStatusLabel.setText("Company name is required.");
            return;
        }

        saveButton.setDisable(true);
        formStatusLabel.setText("");

        if (editingCompanyId == null) {
            Long userId;
            try {
                userId = Long.parseLong(userIdField.getText().trim());
            } catch (NumberFormatException ex) {
                saveButton.setDisable(false);
                formStatusLabel.setText("A valid numeric User ID is required to create a new company profile.");
                return;
            }

            CompanyCreateRequest request = new CompanyCreateRequest();
            request.setUserId(userId);
            request.setCompanyName(nameField.getText().trim());
            request.setIndustry(blankToNull(industryField.getText()));
            request.setLocation(blankToNull(locationField.getText()));
            request.setWebsite(blankToNull(websiteField.getText()));

            UiUtils.runAsync(
                    () -> companyService.create(request),
                    created -> onSaveDone("Company created successfully."),
                    error -> onSaveError(error.getMessage())
            );
        } else {
            CompanyUpdateRequest request = new CompanyUpdateRequest();
            request.setCompanyName(nameField.getText().trim());
            request.setIndustry(blankToNull(industryField.getText()));
            request.setLocation(blankToNull(locationField.getText()));
            request.setWebsite(blankToNull(websiteField.getText()));

            UiUtils.runAsync(
                    () -> companyService.update(editingCompanyId, request),
                    updated -> onSaveDone("Company updated successfully."),
                    error -> onSaveError(error.getMessage())
            );
        }
    }

    private void onSaveDone(String message) {
        javafx.application.Platform.runLater(() -> {
            saveButton.setDisable(false);
            formStatusLabel.setStyle("-fx-text-fill: #2e7d32;");
            formStatusLabel.setText(message);
            resetForm();
            loadCompanies();
        });
    }

    private void onSaveError(String message) {
        javafx.application.Platform.runLater(() -> {
            saveButton.setDisable(false);
            formStatusLabel.setStyle("-fx-text-fill: #c0392b;");
            formStatusLabel.setText(message);
        });
    }

    private void deleteCompany(CompanyDTO company) {
        UiUtils.runAsync(
                () -> {
                    companyService.delete(company.getId());
                    return null;
                },
                v -> {
                    UiUtils.showInfo("Company deleted.");
                    loadCompanies();
                },
                error -> UiUtils.showError("Failed to delete: " + error.getMessage())
        );
    }

    private void addFormRow(GridPane grid, int row, String label, TextField field) {
        Label l = new Label(label + ":");
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #555555;");
        field.setPrefWidth(280);
        grid.add(l, 0, row);
        grid.add(field, 1, row);
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}