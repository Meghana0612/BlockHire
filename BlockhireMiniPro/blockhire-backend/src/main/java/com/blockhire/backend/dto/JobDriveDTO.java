package com.blockhire.backend.dto;

import com.blockhire.backend.entity.JobDrive;
import com.blockhire.backend.entity.enums.DriveStatus;

import java.time.LocalDate;

public class JobDriveDTO {

    private Long id;
    private Long companyId;
    private String companyName;
    private String jobRole;
    private String jobDescription;
    private Double minCgpa;
    private String eligibleBranches;
    private Integer maxBacklogs;
    private Double packageLpa;
    private String location;
    private LocalDate deadline;
    private DriveStatus driveStatus;

    public JobDriveDTO() {
    }

    public JobDriveDTO(JobDrive jobDrive) {
        this.id = jobDrive.getId();
        if (jobDrive.getCompany() != null) {
            this.companyId = jobDrive.getCompany().getId();
            this.companyName = jobDrive.getCompany().getCompanyName();
        }
        this.jobRole = jobDrive.getJobRole();

        this.jobDescription = jobDrive.getJobDescription();
        this.minCgpa = jobDrive.getMinCgpa();
        this.eligibleBranches = jobDrive.getEligibleBranches();
        this.maxBacklogs = jobDrive.getMaxBacklogs();
        this.packageLpa = jobDrive.getPackageLpa();
        this.location = jobDrive.getLocation();
        this.deadline = jobDrive.getDeadline();
        this.driveStatus = jobDrive.getDriveStatus();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;

    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public Double getMinCgpa() {
        return minCgpa;
    }

    public void setMinCgpa(Double minCgpa) {
        this.minCgpa = minCgpa;
    }

    public String getEligibleBranches() {
        return eligibleBranches;
    }

    public void setEligibleBranches(String eligibleBranches) {
        this.eligibleBranches = eligibleBranches;

    }

    public Integer getMaxBacklogs() {
        return maxBacklogs;
    }

    public void setMaxBacklogs(Integer maxBacklogs) {
        this.maxBacklogs = maxBacklogs;
    }

    public Double getPackageLpa() {
        return packageLpa;
    }

    public void setPackageLpa(Double packageLpa) {
        this.packageLpa = packageLpa;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;

    }

    public DriveStatus getDriveStatus() {
        return driveStatus;
    }

    public void setDriveStatus(DriveStatus driveStatus) {
        this.driveStatus = driveStatus;
    }
}