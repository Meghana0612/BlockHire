package com.blockhire.backend.controller;

import com.blockhire.backend.dto.ApiResponse;
import com.blockhire.backend.dto.DocumentDTO;
import com.blockhire.backend.dto.StudentDTO;
import com.blockhire.backend.dto.StudentUpdateRequest;
import com.blockhire.backend.entity.enums.DocumentType;
import com.blockhire.backend.service.DocumentService;
import com.blockhire.backend.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final DocumentService documentService;

    public StudentController(StudentService studentService, DocumentService documentService) {
        this.studentService = studentService;
        this.documentService = documentService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentDTO>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(studentService.getById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentDTO>> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody StudentUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated", studentService.updateProfile(id, request)));
    }

    // ---------- Resume ----------

    @PostMapping(value = "/{id}/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<DocumentDTO>> uploadResume(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        DocumentDTO dto = documentService.upload(id, DocumentType.RESUME, file);
        return ResponseEntity.ok(ApiResponse.success("Resume uploaded successfully", dto));
    }

    @GetMapping("/{id}/resume")
    public ResponseEntity<ApiResponse<DocumentDTO>> getResume(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(documentService.getLatest(id, DocumentType.RESUME)));
    }

    /**
     * Serves the raw PDF bytes so the desktop client can open/preview it.
     * Temporary local-disk retrieval — will read from IPFS instead once
     * that phase replaces LocalDiskStorageService.
     */
    @GetMapping("/{id}/resume/file")
    public ResponseEntity<byte[]> downloadResumeFile(@PathVariable Long id) {
        byte[] bytes = documentService.getLatestFileBytes(id, DocumentType.RESUME);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"resume.pdf\"")
                .body(bytes);
    }

    // ---------- Certificate ----------

    @PostMapping(value = "/{id}/certificate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<DocumentDTO>> uploadCertificate(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        DocumentDTO dto = documentService.upload(id, DocumentType.CERTIFICATE, file);
        return ResponseEntity.ok(ApiResponse.success("Certificate uploaded successfully", dto));
    }

    @GetMapping("/{id}/certificate")
    public ResponseEntity<ApiResponse<DocumentDTO>> getCertificate(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(documentService.getLatest(id, DocumentType.CERTIFICATE)));
    }

    @GetMapping("/{id}/certificate/file")
    public ResponseEntity<byte[]> downloadCertificateFile(@PathVariable Long id) {
        byte[] bytes = documentService.getLatestFileBytes(id, DocumentType.CERTIFICATE);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"certificate.pdf\"")
                .body(bytes);
    }
}