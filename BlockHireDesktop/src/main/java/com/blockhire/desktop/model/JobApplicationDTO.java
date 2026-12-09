package com.blockhire.desktop.model;

import java.time.LocalDateTime;

public class JobApplicationDTO {
    private Long id;
    private Long studentId;
    private String studentName;
    private String rollNumber;
    private Long jobDriveId;
    private String jobRole;
    private String companyName;
    private LocalDateTime applicationDate;
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public Long getJobDriveId() { return jobDriveId; }
    public void setJobDriveId(Long jobDriveId) { this.jobDriveId = jobDriveId; }
    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public LocalDateTime getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDateTime applicationDate) { this.applicationDate = applicationDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}