package com.blockhire.desktop.ui.admin;

import com.blockhire.desktop.MainApp;
import com.blockhire.desktop.model.AdminDashboardDTO;
import com.blockhire.desktop.service.AdminService;
import com.blockhire.desktop.session.SessionManager;
import com.blockhire.desktop.ui.auth.LoginView;
import com.blockhire.desktop.ui.common.DashboardShell;
import com.blockhire.desktop.ui.common.NavItem;
import com.blockhire.desktop.ui.common.StatCard;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class AdminDashboardView {

    private final AdminService adminService = new AdminService();
    private DashboardShell shell;

    public Parent build() {
        var user = SessionManager.getCurrentUser();

        List<NavItem> items = List.of(
                new NavItem("Dashboard", this::showDashboard),
                new NavItem("Students", () -> shell.setContent(new StudentManagementView().build())),
                new NavItem("Companies", () -> shell.setContent(new CompanyManagementView().build())),
                new NavItem("Job Drives", () -> shell.setContent(new JobDriveManagementAdminView().build())),
                new NavItem("Applications", () -> shell.setContent(new ApplicationManagementView().build())),
                new NavItem("Placements", () -> shell.setContent(new PlacementApprovalView().build())),
                new NavItem("Blockchain Audit", () -> shell.setContent(new BlockchainAuditView().build())),
                new NavItem("Reports", () -> shell.setContent(new ReportsView().build()))
        );

        shell = new DashboardShell("BlockHire", "Admin Dashboard", user.getFullName(), user.getRole(),
                items, this::logout);

        showDashboard();
        return shell.build();
    }

    private void showDashboard() {
        shell.setContent(new Label("Loading dashboard statistics..."));
        UiUtils.runAsync(
                adminService::getDashboard,
                this::renderStats,
                error -> shell.setContent(new Label("Failed to load dashboard: " + error.getMessage()))
        );
    }

    private void renderStats(AdminDashboardDTO stats) {
        javafx.application.Platform.runLater(() -> {
            Label heading = new Label("Placement Overview");
            heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

            HBox cardsRow = new HBox(16,
                    new StatCard(String.valueOf(stats.getTotalStudents()), "Total Students", "#1a2340"),
                    new StatCard(String.valueOf(stats.getTotalCompanies()), "Total Companies", "#1a2340"),
                    new StatCard(String.valueOf(stats.getActiveJobDrives()), "Active Drives", "#1a2340"),
                    new StatCard(String.valueOf(stats.getTotalApplications()), "Applications", "#1a2340"),
                    new StatCard(String.valueOf(stats.getSelectedStudents()), "Selected", "#e0a800"),
                    new StatCard(String.valueOf(stats.getHiredStudents()), "Placed", "#2e7d32")
            );

            VBox box = new VBox(16, heading, cardsRow);
            shell.setContent(box);
        });
    }

    private void logout() {
        SessionManager.clear();
        MainApp.setRoot(new LoginView().build());
    }
}