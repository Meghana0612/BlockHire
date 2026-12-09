package com.blockhire.backend.controller;

import com.blockhire.backend.dto.*;
import com.blockhire.backend.service.BlockchainService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blockchain")
public class BlockchainController {

    private final BlockchainService blockchainService;

    public BlockchainController(BlockchainService blockchainService) {
        this.blockchainService = blockchainService;
    }

    @PostMapping("/document")
    public ResponseEntity<ApiResponse<BlockchainRecordDTO>> recordDocument(
            @Valid @RequestBody BlockchainDocumentRequest request) {
        BlockchainRecordDTO dto = blockchainService.recordDocument(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Document hash recorded on blockchain", dto));
    }

    @GetMapping("/document/verify")
    public ResponseEntity<ApiResponse<DocumentVerifyResponse>> verifyDocument(
            @RequestParam Long studentId,
            @RequestParam String documentType,
            @RequestParam String documentHash) {
        DocumentVerifyResponse response = blockchainService.verifyDocument(studentId, documentType, documentHash);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/event")
    public ResponseEntity<ApiResponse<RecruitmentEventDTO>> recordEvent(
            @Valid @RequestBody RecruitmentEventRequest request) {
        RecruitmentEventDTO dto = blockchainService.recordEvent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Recruitment event recorded on blockchain", dto));
    }

    @GetMapping("/events/{applicationId}")
    public ResponseEntity<ApiResponse<List<RecruitmentEventDTO>>> getEvents(@PathVariable Long applicationId) {
        return ResponseEntity.ok(ApiResponse.success(blockchainService.getEvents(applicationId)));
    }
}