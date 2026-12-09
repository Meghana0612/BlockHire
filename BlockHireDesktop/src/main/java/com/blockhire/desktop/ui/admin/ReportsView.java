package com.blockhire.desktop.ui.admin;

import com.blockhire.desktop.model.AdminDashboardDTO;
import com.blockhire.desktop.model.BranchPlacementStatsDTO;
import com.blockhire.desktop.service.AdminDataAggregator;
import com.blockhire.desktop.service.AdminService;
import com.blockhire.desktop.ui.admin.model.CompanyWiseStatsRow;
import com.blockhire.desktop.ui.common.StatCard;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ReportsView {

    private final AdminService adminService = new AdminService();
    private final AdminDataAggregator aggregator = new AdminDataAggregator();
    private final VBox root = new VBox(24);

    public Node build() {
        Label heading = new Label("Placement Reports");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        VBox summarySection = sectionContainer();
        summarySection.getChildren().add(new Label("Loading summary..."));

        VBox companySection = sectionContainer();
        Label companyHeading = new Label("Company-wise Statistics");
        companyHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");
        TableView<CompanyWiseStatsRow> companyTable = buildCompanyTable();
        companySection.getChildren().setAll(companyHeading, companyTable);

        VBox branchSection = sectionContainer();
        Label branchHeading = new Label("Branch-wise Statistics");
        branchHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");
        TableView<BranchPlacementStatsDTO> branchTable = buildBranchTable();
        branchSection.getChildren().setAll(branchHeading, branchTable);

        root.getChildren().setAll(heading, summarySection, companySection, branchSection);

        loadSummary(summarySection);
        loadCompanyStats(companyTable);
        loadBranchStats(branchTable);

        return root;
    }

    private VBox sectionContainer() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(18));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 6; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        return box;
    }

    private void loadSummary(VBox summarySection) {
        UiUtils.runAsync(
                adminService::getDashboard,
                (AdminDashboardDTO stats) -> javafx.application.Platform.runLater(() -> {
                    HBox row = new HBox(16,
                            new StatCard(String.valueOf(stats.getTotalApplications()), "Total Applications", "#1a2340"),
                            new StatCard(String.valueOf(stats.getSelectedStudents()), "Selections", "#e0a800"),
                            new StatCard(String.valueOf(stats.getHiredStudents()), "Placements", "#2e7d32")
                    );
                    summarySection.getChildren().setAll(row);
                }),
                error -> summarySection.getChildren().setAll(new Label("Failed to load summary: " + error.getMessage()))
        );
    }

    private TableView<CompanyWiseStatsRow> buildCompanyTable() {
        TableView<CompanyWiseStatsRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<CompanyWiseStatsRow, String> nameCol = new TableColumn<>("Company");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("companyName"));

        TableColumn<CompanyWiseStatsRow, Long> totalCol = new TableColumn<>("Total Applications");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalApplications"));

        TableColumn<CompanyWiseStatsRow, Long> selectedCol = new TableColumn<>("Selected");
        selectedCol.setCellValueFactory(new PropertyValueFactory<>("selected"));

        TableColumn<CompanyWiseStatsRow, Long> hiredCol = new TableColumn<>("Hired");
        hiredCol.setCellValueFactory(new PropertyValueFactory<>("hired"));

        table.getColumns().add(nameCol);
        table.getColumns().add(totalCol);
        table.getColumns().add(selectedCol);
        table.getColumns().add(hiredCol);
        return table;
    }

    private void loadCompanyStats(TableView<CompanyWiseStatsRow> table) {
        UiUtils.runAsync(
                aggregator::getCompanyWiseStats,
                rows -> javafx.application.Platform.runLater(() -> table.getItems().setAll(rows)),
                error -> UiUtils.showError("Failed to load company-wise stats: " + error.getMessage())
        );
    }

    private TableView<BranchPlacementStatsDTO> buildBranchTable() {
        TableView<BranchPlacementStatsDTO> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<BranchPlacementStatsDTO, String> branchCol = new TableColumn<>("Branch");
        branchCol.setCellValueFactory(new PropertyValueFactory<>("branch"));

        TableColumn<BranchPlacementStatsDTO, Long> totalCol = new TableColumn<>("Total Students");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalStudents"));

        TableColumn<BranchPlacementStatsDTO, Long> placedCol = new TableColumn<>("Placed");
        placedCol.setCellValueFactory(new PropertyValueFactory<>("placedStudents"));

        TableColumn<BranchPlacementStatsDTO, Double> percentCol = new TableColumn<>("Placement %");
        percentCol.setCellValueFactory(new PropertyValueFactory<>("placementPercentage"));

        table.getColumns().add(branchCol);
        table.getColumns().add(totalCol);
        table.getColumns().add(placedCol);
        table.getColumns().add(percentCol);
        return table;
    }

    private void loadBranchStats(TableView<BranchPlacementStatsDTO> table) {
        UiUtils.runAsync(
                adminService::getPlacementStatistics,
                stats -> javafx.application.Platform.runLater(() -> table.getItems().setAll(stats)),
                error -> UiUtils.showError("Failed to load branch-wise stats: " + error.getMessage())
        );
    }
}