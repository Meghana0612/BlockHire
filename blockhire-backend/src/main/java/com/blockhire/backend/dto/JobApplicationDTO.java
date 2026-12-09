package com.blockhire.backend.dto;

import com.blockhire.backend.entity.JobApplication;
import com.blockhire.backend.entity.enums.ApplicationStatus;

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
    private ApplicationStatus status;

    public JobApplicationDTO() {
    }

    public JobApplicationDTO(JobApplication application) {
        this.id = application.getId();
        if (application.getStudent() != null) {
            this.studentId = application.getStudent().getId();
            this.rollNumber = application.getStudent().getRollNumber();
            if (application.getStudent().getUser() != null) {
                this.studentName = application.getStudent().getUser().getFullName();
            }
        }
        if (application.getJobDrive() != null) {
            this.jobDriveId = application.getJobDrive().getId();
            this.jobRole = application.getJobDrive().getJobRole();
            if (application.getJobDrive().getCompany() != null) {
                this.companyName = application.getJobDrive().getCompany().getCompanyName();
            }
        }
        this.applicationDate = application.getApplicationDate();
        this.status = application.getStatus();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public Long getJobDriveId() {
        return jobDriveId;
    }

    public void setJobDriveId(Long jobDriveId) {
        this.jobDriveId = jobDriveId;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public LocalDateTime getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(LocalDateTime applicationDate) {
        this.applicationDate = applicationDate;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }
}