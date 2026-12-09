package com.blockhire.desktop.model;

public class ApplicationRequest {
    private Long studentId;
    private Long jobDriveId;

    public ApplicationRequest() {}

    public ApplicationRequest(Long studentId, Long jobDriveId) {
        this.studentId = studentId;
        this.jobDriveId = jobDriveId;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getJobDriveId() { return jobDriveId; }
    public void setJobDriveId(Long jobDriveId) { this.jobDriveId = jobDriveId; }
}