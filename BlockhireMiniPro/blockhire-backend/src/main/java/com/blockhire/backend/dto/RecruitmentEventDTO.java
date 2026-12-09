package com.blockhire.backend.dto;

import com.blockhire.backend.entity.RecruitmentEvent;

import java.time.LocalDateTime;

public class RecruitmentEventDTO {

    private Long id;
    private Long applicationId;
    private String eventType;
    private String eventData;
    private String transactionHash;
    private LocalDateTime recordedAt;

    public RecruitmentEventDTO() {
    }

    public RecruitmentEventDTO(RecruitmentEvent event) {
        this.id = event.getId();
        if (event.getApplication() != null) {
            this.applicationId = event.getApplication().getId();
        }
        this.eventType = event.getEventType();
        this.eventData = event.getEventData();
        this.transactionHash = event.getTransactionHash();
        this.recordedAt = event.getRecordedAt();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getEventData() {
        return eventData;
    }

    public void setEventData(String eventData) {
        this.eventData = eventData;
    }

    public String getTransactionHash() {
        return transactionHash;
    }

    public void setTransactionHash(String transactionHash) {
        this.transactionHash = transactionHash;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}