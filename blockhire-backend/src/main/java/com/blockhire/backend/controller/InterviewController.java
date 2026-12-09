package com.blockhire.backend.controller;

import com.blockhire.backend.dto.ApiResponse;
import com.blockhire.backend.dto.InterviewCreateRequest;
import com.blockhire.backend.dto.InterviewDTO;
import com.blockhire.backend.service.InterviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<InterviewDTO>> create(@Valid @RequestBody InterviewCreateRequest request) {
        InterviewDTO dto = interviewService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Interview scheduled", dto));
    }

    @GetMapping("/application/{applicationId}")
    public ResponseEntity<ApiResponse<List<InterviewDTO>>> getByApplication(@PathVariable Long applicationId) {
        return ResponseEntity.ok(ApiResponse.success(interviewService.getByApplication(applicationId)));
    }
}