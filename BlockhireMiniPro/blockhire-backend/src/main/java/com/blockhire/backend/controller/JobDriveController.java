package com.blockhire.backend.controller;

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

@RestController
@RequestMapping("/api/job-drives")
public class JobDriveController {

    private final JobDriveService jobDriveService;

    public JobDriveController(JobDriveService jobDriveService) {
        this.jobDriveService = jobDriveService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<JobDriveDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(jobDriveService.getAll()));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<JobDriveDTO>>> getActiveDrives() {
        return ResponseEntity.ok(ApiResponse.success(jobDriveService.getActiveDrives()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<JobDriveDTO>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(jobDriveService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<JobDriveDTO>> create(@Valid @RequestBody JobDriveCreateRequest request) {
        JobDriveDTO dto = jobDriveService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Job drive created", dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<JobDriveDTO>> update(
            @PathVariable Long id,
            @Valid @RequestBody JobDriveUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Job drive updated", jobDriveService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        jobDriveService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Job drive deleted", null));
    }
}