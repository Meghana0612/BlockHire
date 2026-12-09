package com.blockhire.desktop.model;

import java.time.LocalDateTime;

public class InterviewCreateRequest {
    private Long applicationId;
    private LocalDateTime interviewDate;
    private String interviewType;
    private String interviewer;
    private String location;

    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }
    public LocalDateTime getInterviewDate() { return interviewDate; }
    public void setInterviewDate(LocalDateTime interviewDate) { this.interviewDate = interviewDate; }
    public String getInterviewType() { return interviewType; }
    public void setInterviewType(String interviewType) { this.interviewType = interviewType; }
    public String getInterviewer() { return interviewer; }
    public void setInterviewer(String interviewer) { this.interviewer = interviewer; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}