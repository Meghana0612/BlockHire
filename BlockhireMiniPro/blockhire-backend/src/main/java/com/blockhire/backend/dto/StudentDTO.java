package com.blockhire.backend.dto;

import com.blockhire.backend.entity.Student;

public class StudentDTO {

    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String walletAddress;
    private String rollNumber;
    private String branch;
    private Double cgpa;
    private Integer backlogs;
    private String phone;
    private String resumeStatus;
    private String certificateStatus;

    public StudentDTO() {
    }

    public StudentDTO(Student student) {
        this.id = student.getId();
        if (student.getUser() != null) {
            this.userId = student.getUser().getId();
            this.fullName = student.getUser().getFullName();
            this.email = student.getUser().getEmail();
            this.walletAddress = student.getUser().getWalletAddress();
        }
        this.rollNumber = student.getRollNumber();
        this.branch = student.getBranch();
        this.cgpa = student.getCgpa();
        this.backlogs = student.getBacklogs();
        this.phone = student.getPhone();
        this.resumeStatus = student.getResumeStatus();
        this.certificateStatus = student.getCertificateStatus();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getWalletAddress() {
        return walletAddress;
    }

    public void setWalletAddress(String walletAddress) {
        this.walletAddress = walletAddress;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public Double getCgpa() {
        return cgpa;
    }

    public void setCgpa(Double cgpa) {
        this.cgpa = cgpa;
    }

    public Integer getBacklogs() {
        return backlogs;
    }

    public void setBacklogs(Integer backlogs) {
        this.backlogs = backlogs;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getResumeStatus() {
        return resumeStatus;
    }

    public void setResumeStatus(String resumeStatus) {
        this.resumeStatus = resumeStatus;
    }

    public String getCertificateStatus() {
        return certificateStatus;
    }

    public void setCertificateStatus(String certificateStatus) {
        this.certificateStatus = certificateStatus;
    }
}