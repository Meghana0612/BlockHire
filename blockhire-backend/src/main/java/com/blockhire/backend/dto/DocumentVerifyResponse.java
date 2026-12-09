package com.blockhire.backend.dto;

import com.blockhire.backend.entity.enums.DocumentType;

public class DocumentVerifyResponse {

    private boolean verified;
    private Long studentId;
    private DocumentType documentType;
    private String documentHash;

    public DocumentVerifyResponse() {
    }

    public DocumentVerifyResponse(boolean verified, Long studentId, DocumentType documentType, String documentHash) {
        this.verified = verified;
        this.studentId = studentId;
        this.documentType = documentType;
        this.documentHash = documentHash;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public void setDocumentType(DocumentType documentType) {
        this.documentType = documentType;
    }

    public String getDocumentHash() {
        return documentHash;
    }

    public void setDocumentHash(String documentHash) {
        this.documentHash = documentHash;
    }
}