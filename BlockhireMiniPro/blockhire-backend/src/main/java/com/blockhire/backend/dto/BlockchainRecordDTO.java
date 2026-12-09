package com.blockhire.backend.dto;

import com.blockhire.backend.entity.BlockchainRecord;
import com.blockhire.backend.entity.enums.DocumentType;

import java.time.LocalDateTime;

public class BlockchainRecordDTO {

    private Long id;
    private Long studentId;
    private Long documentId;
    private DocumentType documentType;
    private String documentHash;
    private String ipfsCid;
    private String transactionHash;
    private Long blockNumber;
    private LocalDateTime recordedAt;

    public BlockchainRecordDTO() {
    }

    public BlockchainRecordDTO(BlockchainRecord record) {
        this.id = record.getId();
        if (record.getStudent() != null) {
            this.studentId = record.getStudent().getId();
        }
        if (record.getDocument() != null) {
            this.documentId = record.getDocument().getId();
        }
        this.documentType = record.getDocumentType();
        this.documentHash = record.getDocumentHash();
        this.ipfsCid = record.getIpfsCid();
        this.transactionHash = record.getTransactionHash();
        this.blockNumber = record.getBlockNumber();
        this.recordedAt = record.getRecordedAt();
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

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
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

    public String getIpfsCid() {
        return ipfsCid;
    }

    public void setIpfsCid(String ipfsCid) {
        this.ipfsCid = ipfsCid;
    }

    public String getTransactionHash() {
        return transactionHash;
    }

    public void setTransactionHash(String transactionHash) {
        this.transactionHash = transactionHash;
    }

    public Long getBlockNumber() {
        return blockNumber;
    }

    public void setBlockNumber(Long blockNumber) {
        this.blockNumber = blockNumber;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}