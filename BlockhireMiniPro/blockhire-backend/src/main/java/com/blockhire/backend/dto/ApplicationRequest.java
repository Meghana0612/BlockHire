package com.blockhire.backend.dto;

import jakarta.validation.constraints.NotNull;

public class ApplicationRequest {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Job drive ID is required")
    private Long jobDriveId;

    public ApplicationRequest() {
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getJobDriveId() {
        return jobDriveId;
    }

    public void setJobDriveId(Long jobDriveId) {
        this.jobDriveId = jobDriveId;
    }
}