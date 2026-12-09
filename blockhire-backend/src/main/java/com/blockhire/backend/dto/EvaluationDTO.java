package com.blockhire.backend.dto;

import com.blockhire.backend.entity.Evaluation;
import com.blockhire.backend.entity.enums.Recommendation;

public class EvaluationDTO {

    private Long id;
    private Long applicationId;
    private Double technicalScore;
    private Double communicationScore;
    private Double overallScore;
    private String remarks;
    private Recommendation recommendation;

    public EvaluationDTO() {
    }

    public EvaluationDTO(Evaluation evaluation) {
        this.id = evaluation.getId();
        if (evaluation.getApplication() != null) {
            this.applicationId = evaluation.getApplication().getId();
        }
        this.technicalScore = evaluation.getTechnicalScore();
        this.communicationScore = evaluation.getCommunicationScore();
        this.overallScore = evaluation.getOverallScore();
        this.remarks = evaluation.getRemarks();
        this.recommendation = evaluation.getRecommendation();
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

    public Recommendation getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(Recommendation recommendation) {
        this.recommendation = recommendation;
    }
}