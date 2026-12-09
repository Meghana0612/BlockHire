package com.blockhire.backend.controller.admin;

import com.blockhire.backend.dto.ApiResponse;
import com.blockhire.backend.dto.JobDriveCreateRequest;
import com.blockhire.backend.dto.JobDriveDTO;
import com.blockhire.backend.dto.JobDriveUpdateRequest;
import com.blockhire.backend.service.JobDriveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin oversight of all job drives across all companies. Delegates to
 * JobDriveService (Phase 5) for the same reason as AdminCompanyController.
 */
@RestController
@RequestMapping("/api/admin/job-drives")
public class AdminJobDriveController {

    private final JobDriveService jobDriveService;

    public AdminJobDriveController(JobDriveService jobDriveService) {
        this.jobDriveService = jobDriveService;
    }

    @GetMapping
    public ApiResponse<List<JobDriveDTO>> getAll() {
        return ApiResponse.success(jobDriveService.getAll());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<JobDriveDTO>> create(@Valid @RequestBody JobDriveCreateRequest request) {
        JobDriveDTO dto = jobDriveService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Job drive created", dto));
    }

    @PutMapping("/{id}")
    public ApiResponse<JobDriveDTO> update(@PathVariable Long id, @Valid @RequestBody JobDriveUpdateRequest request) {
        return ApiResponse.success("Job drive updated", jobDriveService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        jobDriveService.delete(id);
        return ApiResponse.success("Job drive deleted", null);
    }
}