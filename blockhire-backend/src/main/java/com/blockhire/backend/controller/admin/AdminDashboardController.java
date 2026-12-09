package com.blockhire.backend.controller.admin;

import com.blockhire.backend.dto.AdminDashboardDTO;
import com.blockhire.backend.dto.ApiResponse;
import com.blockhire.backend.dto.BranchPlacementStatsDTO;
import com.blockhire.backend.service.AdminDashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    public AdminDashboardController(AdminDashboardService adminDashboardService) {
        this.adminDashboardService = adminDashboardService;
    }

    @GetMapping
    public ApiResponse<AdminDashboardDTO> getDashboard() {
        return ApiResponse.success(adminDashboardService.getDashboard());
    }

    /** Bonus: branch-wise placement percentage, useful for the admin reports screen. */
    @GetMapping("/placement-statistics")
    public ApiResponse<List<BranchPlacementStatsDTO>> getPlacementStatistics() {
        return ApiResponse.success(adminDashboardService.getBranchWisePlacementStats());
    }
}