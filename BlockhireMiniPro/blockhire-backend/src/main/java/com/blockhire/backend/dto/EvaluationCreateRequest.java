package com.blockhire.backend.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public class EvaluationCreateRequest {

    @NotNull(message = "Application ID is required")
    private Long applicationId;

    @NotNull(message = "Technical score is required")
    @DecimalMin(value = "0.0", message = "Technical score cannot be negative")
    @DecimalMax(value = "100.0", message = "Technical score cannot exceed 100")
    private Double technicalScore;

    @NotNull(message = "Communication score is required")
    @DecimalMin(value = "0.0", message = "Communication score cannot be negative")
    @DecimalMax(value = "100.0", message = "Communication score cannot exceed 100")
    private Double communicationScore;

    @NotNull(message = "Overall score is required")
    @DecimalMin(value = "0.0", message = "Overall score cannot be negative")
    @DecimalMax(value = "100.0", message = "Overall score cannot exceed 100")
    private Double overallScore;

    private String remarks;

    /** Optional: STRONG_HIRE, HIRE, NO_HIRE, STRONG_NO_HIRE */
    private String recommendation;

    public EvaluationCreateRequest() {
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public Double getTechnicalScore() {
        return technicalScore;
    }

    public void setTechnicalScore(Double technicalScore) {
        this.technicalScore = technicalScore;
    }

    public Double getCommunicationScore() {
        return communicationScore;
    }

    public void setCommunicationScore(Double communicationScore) {
        this.communicationScore = communicationScore;
    }

    public Double getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(Double overallScore) {
        this.overallScore = overallScore;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }
}