package com.blockhire.desktop.ui.company;

import com.blockhire.desktop.MainApp;
import com.blockhire.desktop.model.CompanyDTO;
import com.blockhire.desktop.service.CompanyDataAggregator;
import com.blockhire.desktop.service.CompanyService;
import com.blockhire.desktop.session.SessionManager;
import com.blockhire.desktop.ui.auth.LoginView;
import com.blockhire.desktop.ui.common.*;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class CompanyDashboardView {

    private final CompanyService companyService = new CompanyService();
    private final CompanyDataAggregator aggregator = new CompanyDataAggregator();
    private DashboardShell shell;

    public Parent build() {
        var user = SessionManager.getCurrentUser();

        List<NavItem> items = List.of(
                new NavItem("Dashboard", this::showDashboard),
                new NavItem("Company Profile", () -> shell.setContent(
                        new CompanyProfileView(user.getUserId(), this::showDashboard).build())),
                new NavItem("Job Drives", () -> shell.setContent(
                        new JobDriveManagementView(currentCompanyId()).build())),
                new NavItem("Applicants", () -> shell.setContent(
                        new ApplicantView(currentCompanyId()).build())),
                new NavItem("Interviews", () -> shell.setContent(
                        new InterviewManagementView(currentCompanyId()).build())),
                new NavItem("Evaluations", () -> shell.setContent(
                        new EvaluationView(currentCompanyId()).build())),
                new NavItem("Offers", () -> shell.setContent(
                        new OfferManagementView(currentCompanyId()).build())),
                new NavItem("Document Verification", () -> shell.setContent(
                        new CompanyDocumentVerificationView(currentCompanyId()).build()))
        );

        shell = new DashboardShell("BlockHire", "Company Dashboard", user.getFullName(), user.getRole(),
                items, this::logout);

        showDashboard();
        return shell.build();
    }

    private Long currentCompanyId() {
        Long id = SessionManager.getCurrentUser().getProfileId();
        if (id == null) {
            UiUtils.showError("Please create your company profile first (see \"Company Profile\" in the sidebar).");
        }
        return id;
    }

    private void showDashboard() {
        Long profileId = SessionManager.getCurrentUser().getProfileId();
        if (profileId == null) {
            showNoProfileState();
            return;
        }

        shell.setContent(new Label("Loading dashboard..."));
        UiUtils.runAsync(
                () -> companyService.getById(profileId),
                company -> UiUtils.runAsync(
                        () -> aggregator.getDashboardStats(profileId),
                        stats -> renderDashboard(company, stats),
                        error -> shell.setContent(new Label("Failed to load statistics: " + error.getMessage()))
                ),
                error -> shell.setContent(new Label("Failed to load company profile: " + error.getMessage()))
        );
    }

    private void showNoProfileState() {
        Label message = new Label("You haven't set up your company profile yet.");
        message.setStyle("-fx-font-size: 15px; -fx-text-fill: #555555;");

        Button setupButton = new Button("Set Up Company Profile");
        setupButton.setStyle("-fx-background-color: #1a2340; -fx-text-fill: white; -fx-padding: 10 20;");
        setupButton.setOnAction(e -> shell.setContent(
                new CompanyProfileView(SessionManager.getCurrentUser().getUserId(), this::showDashboard).build()));

        shell.setContent(new VBox(16, message, setupButton));
    }

    private void renderDashboard(CompanyDTO company, CompanyDataAggregator.CompanyDashboardStats stats) {
        javafx.application.Platform.runLater(() -> {
            Label heading = new Label("Welcome, " + company.getCompanyName());
            heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

            HBox cardsRow = new HBox(16,
                    new StatCard(String.valueOf(stats.getActiveDrives()), "Active Drives", "#1a2340"),
                    new StatCard(String.valueOf(stats.getTotalApplications()), "Applications", "#1a2340"),
                    new StatCard(String.valueOf(stats.getTotalInterviews()), "Interviews", "#e0a800"),
                    new StatCard(String.valueOf(stats.getSelected()), "Selected", "#2e7d32"),
                    new StatCard(String.valueOf(stats.getTotalOffers()), "Offers", "#2e7d32")
            );

            GridPane profileGrid = new GridPane();
            profileGrid.setHgap(16);
            profileGrid.setVgap(10);
            profileGrid.setPadding(new Insets(10));
            addRow(profileGrid, 0, "Company Name", company.getCompanyName());
            addRow(profileGrid, 1, "Email", company.getEmail());
            addRow(profileGrid, 2, "Industry", nullSafe(company.getIndustry()));
            addRow(profileGrid, 3, "Location", nullSafe(company.getLocation()));

            VBox profileBox = new VBox(10, profileGrid);
            profileBox.setPadding(new Insets(18));
            profileBox.setStyle("-fx-background-color: white; -fx-background-radius: 6; "
                    + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");

            VBox box = new VBox(20, heading, cardsRow, profileBox);
            shell.setContent(box);
        });
    }

    private void addRow(GridPane grid, int row, String label, String value) {
        Label l = new Label(label + ":");
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #555555;");
        grid.add(l, 0, row);
        grid.add(new Label(value), 1, row);
    }

    private String nullSafe(String value) {
        return value == null ? "Not set" : value;
    }

    private void logout() {
        SessionManager.clear();
        MainApp.setRoot(new LoginView().build());
    }
}