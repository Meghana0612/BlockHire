package com.blockhire.backend.controller.admin;

import com.blockhire.backend.dto.ApiResponse;
import com.blockhire.backend.dto.JobApplicationDTO;
import com.blockhire.backend.service.ApplicationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/applications")
public class AdminApplicationController {

    private final ApplicationService applicationService;

    public AdminApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping
    public ApiResponse<List<JobApplicationDTO>> getAll() {
        return ApiResponse.success(applicationService.getAll());
    }

    @PutMapping("/{id}/approve")
    public ApiResponse<JobApplicationDTO> approve(@PathVariable Long id) {
        return ApiResponse.success("Candidate approved and marked as HIRED", applicationService.approve(id));
    }
}