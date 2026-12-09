package com.blockhire.desktop.ui.company.model;

import com.blockhire.desktop.model.EvaluationDTO;
import com.blockhire.desktop.model.JobApplicationDTO;

public class EvaluationRow {
    private final EvaluationDTO evaluation;
    private final JobApplicationDTO application;

    public EvaluationRow(EvaluationDTO evaluation, JobApplicationDTO application) {
        this.evaluation = evaluation;
        this.application = application;
    }

    public String getCandidateName() { return application.getStudentName(); }
    public Double getTechnicalScore() { return evaluation.getTechnicalScore(); }
    public Double getCommunicationScore() { return evaluation.getCommunicationScore(); }
    public Double getOverallScore() { return evaluation.getOverallScore(); }
    public String getRemarks() { return evaluation.getRemarks(); }
    public String getRecommendation() { return evaluation.getRecommendation(); }
}