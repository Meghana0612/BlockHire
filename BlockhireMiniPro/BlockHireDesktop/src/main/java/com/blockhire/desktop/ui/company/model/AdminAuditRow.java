package com.blockhire.desktop.ui.admin.model;

/**
 * A single blockchain audit entry — either a document hash recording
 * (from a student's resume/certificate upload) or a recruitment event
 * (only present if something explicitly called the blockchain event API).
 * "verifiable" is true only for document rows, since the smart contract
 * exposes verifyDocument() but has no equivalent verify call for events.
 */
public class AdminAuditRow {
    private final String transactionHash;
    private final String eventType;
    private final String subject;
    private final String timestamp;
    private final boolean recordedOnChain;
    private final boolean verifiable;
    private final Long studentId;
    private final String documentType;
    private final String documentHash;

    public AdminAuditRow(String transactionHash, String eventType, String subject, String timestamp,
                         boolean recordedOnChain, boolean verifiable, Long studentId,
                         String documentType, String documentHash) {
        this.transactionHash = transactionHash;
        this.eventType = eventType;
        this.subject = subject;
        this.timestamp = timestamp;
        this.recordedOnChain = recordedOnChain;
        this.verifiable = verifiable;
        this.studentId = studentId;
        this.documentType = documentType;
        this.documentHash = documentHash;
    }

    public String getTransactionHash() { return transactionHash != null ? transactionHash : "Not recorded"; }
    public String getEventType() { return eventType; }
    public String getSubject() { return subject; }
    public String getTimestamp() { return timestamp != null ? timestamp : "—"; }
    public String getVerificationStatus() { return recordedOnChain ? "Recorded on Blockchain" : "Not Recorded"; }
    public boolean isVerifiable() { return verifiable; }
    public Long getStudentId() { return studentId; }
    public String getDocumentType() { return documentType; }
    public String getDocumentHash() { return documentHash; }
}