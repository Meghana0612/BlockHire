package com.blockhire.backend.controller;

import com.blockhire.backend.dto.ApiResponse;
import com.blockhire.backend.dto.EvaluationCreateRequest;
import com.blockhire.backend.dto.EvaluationDTO;
import com.blockhire.backend.service.EvaluationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evaluations")
public class EvaluationController {

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EvaluationDTO>> create(@Valid @RequestBody EvaluationCreateRequest request) {
        EvaluationDTO dto = evaluationService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Evaluation recorded", dto));
    }

    @GetMapping("/application/{applicationId}")
    public ResponseEntity<ApiResponse<List<EvaluationDTO>>> getByApplication(@PathVariable Long applicationId) {
        return ResponseEntity.ok(ApiResponse.success(evaluationService.getByApplication(applicationId)));
    }
}