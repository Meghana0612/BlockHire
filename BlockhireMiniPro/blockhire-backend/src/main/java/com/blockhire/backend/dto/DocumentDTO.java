package com.blockhire.backend.dto;

import com.blockhire.backend.entity.Document;
import com.blockhire.backend.entity.enums.DocumentType;

import java.time.LocalDateTime;

public class DocumentDTO {

    private Long id;
    private Long studentId;
    private DocumentType documentType;
    private String fileName;
    private String ipfsCid;
    private String fileHash;
    private String blockchainTxHash;
    private LocalDateTime uploadedAt;

    public DocumentDTO() {
    }

    public DocumentDTO(Document document) {
        this.id = document.getId();
        if (document.getStudent() != null) {
            this.studentId = document.getStudent().getId();
        }
        this.documentType = document.getDocumentType();
        this.fileName = document.getFileName();
        this.ipfsCid = document.getIpfsCid();
        this.fileHash = document.getFileHash();
        this.blockchainTxHash = document.getBlockchainTxHash();
        this.uploadedAt = document.getUploadedAt();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getIpfsCid() {
        return ipfsCid;
    }

    public void setIpfsCid(String ipfsCid) {
        this.ipfsCid = ipfsCid;
    }

    public String getFileHash() {
        return fileHash;
    }

    public void setFileHash(String fileHash) {
        this.fileHash = fileHash;
    }

    public String getBlockchainTxHash() {
        return blockchainTxHash;
    }

    public void setBlockchainTxHash(String blockchainTxHash) {
        this.blockchainTxHash = blockchainTxHash;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}