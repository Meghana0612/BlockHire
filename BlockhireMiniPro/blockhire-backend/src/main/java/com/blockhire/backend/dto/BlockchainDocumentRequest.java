package com.blockhire.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class BlockchainDocumentRequest {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotBlank(message = "Document type is required (RESUME or CERTIFICATE)")
    private String documentType;

    @NotBlank(message = "Document hash is required")
    private String documentHash;

    private String ipfsCid;

    public BlockchainDocumentRequest() {
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public String getDocumentHash() {
        return documentHash;
    }

    public void setDocumentHash(String documentHash) {
        this.documentHash = documentHash;
    }

    public String getIpfsCid() {
        return ipfsCid;
    }

    public void setIpfsCid(String ipfsCid) {
        this.ipfsCid = ipfsCid;
    }
}