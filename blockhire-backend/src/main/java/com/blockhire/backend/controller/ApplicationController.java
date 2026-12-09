package com.blockhire.backend.controller;

import com.blockhire.backend.dto.ApiResponse;
import com.blockhire.backend.dto.ApplicationRequest;
import com.blockhire.backend.dto.ApplicationStatusUpdateRequest;
import com.blockhire.backend.dto.JobApplicationDTO;
import com.blockhire.backend.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<JobApplicationDTO>> apply(@Valid @RequestBody ApplicationRequest request) {
        JobApplicationDTO dto = applicationService.apply(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Application submitted successfully", dto));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<JobApplicationDTO>>> getByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.success(applicationService.getByStudent(studentId)));
    }

    @GetMapping("/drive/{driveId}")
    public ResponseEntity<ApiResponse<List<JobApplicationDTO>>> getByDrive(@PathVariable Long driveId) {
        return ResponseEntity.ok(ApiResponse.success(applicationService.getByDrive(driveId)));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<JobApplicationDTO>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Application status updated",
                applicationService.updateStatus(id, request)));
    }
}