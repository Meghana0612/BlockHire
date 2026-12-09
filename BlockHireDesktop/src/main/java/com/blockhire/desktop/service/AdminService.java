package com.blockhire.desktop.service;

import com.blockhire.desktop.model.AdminDashboardDTO;
import com.blockhire.desktop.model.BranchPlacementStatsDTO;
import com.blockhire.desktop.model.CompanyDTO;
import com.blockhire.desktop.model.JobDriveDTO;

import java.util.List;

public class AdminService {
    private final ApiService api = new ApiService();

    public AdminDashboardDTO getDashboard() {
        return api.get("/admin/dashboard", AdminDashboardDTO.class);
    }

    public List<BranchPlacementStatsDTO> getPlacementStatistics() {
        return api.getList("/admin/dashboard/placement-statistics", BranchPlacementStatsDTO.class);
    }

    public List<CompanyDTO> getAllCompanies() {
        return api.getList("/admin/companies", CompanyDTO.class);
    }

    public List<JobDriveDTO> getAllJobDrives() {
        return api.getList("/admin/job-drives", JobDriveDTO.class);
    }
}