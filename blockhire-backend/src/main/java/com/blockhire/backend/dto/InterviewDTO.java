package com.blockhire.backend.dto;

import com.blockhire.backend.entity.Interview;
import com.blockhire.backend.entity.enums.InterviewStatus;
import com.blockhire.backend.entity.enums.InterviewType;

import java.time.LocalDateTime;

public class InterviewDTO {

    private Long id;
    private Long applicationId;
    private LocalDateTime interviewDate;
    private InterviewType interviewType;
    private String interviewer;
    private String location;
    private InterviewStatus status;

    public InterviewDTO() {
    }

    public InterviewDTO(Interview interview) {
        this.id = interview.getId();
        if (interview.getApplication() != null) {
            this.applicationId = interview.getApplication().getId();
        }
        this.interviewDate = interview.getInterviewDate();
        this.interviewType = interview.getInterviewType();
        this.interviewer = interview.getInterviewer();
        this.location = interview.getLocation();
        this.status = interview.getStatus();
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

    public LocalDateTime getInterviewDate() {
        return interviewDate;
    }

    public void setInterviewDate(LocalDateTime interviewDate) {
        this.interviewDate = interviewDate;
    }

    public InterviewType getInterviewType() {
        return interviewType;
    }

    public void setInterviewType(InterviewType interviewType) {
        this.interviewType = interviewType;
    }


    public String getInterviewer() {
        return interviewer;
    }

    public void setInterviewer(String interviewer) {
        this.interviewer = interviewer;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public InterviewStatus getStatus() {
        return status;
    }

    public void setStatus(InterviewStatus status) {
        this.status = status;
    }
}