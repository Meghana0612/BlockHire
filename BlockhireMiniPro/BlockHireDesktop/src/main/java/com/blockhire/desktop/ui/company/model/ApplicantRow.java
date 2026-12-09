package com.blockhire.desktop.ui.company.model;

import com.blockhire.desktop.model.JobApplicationDTO;
import com.blockhire.desktop.model.StudentDTO;

/** Flat, table-friendly view combining an application with its student's profile. */
public class ApplicantRow {
    private final JobApplicationDTO application;
    private final StudentDTO student;

    public ApplicantRow(JobApplicationDTO application, StudentDTO student) {
        this.application = application;
        this.student = student;
    }

    public JobApplicationDTO getApplication() { return application; }
    public StudentDTO getStudent() { return student; }

    public Long getApplicationId() { return application.getId(); }
    public Long getStudentId() { return application.getStudentId(); }
    public String getStudentName() { return application.getStudentName(); }
    public String getBranch() { return student != null ? student.getBranch() : "Unknown"; }
    public Double getCgpa() { return student != null ? student.getCgpa() : null; }
    public String getResumeStatus() { return student != null ? student.getResumeStatus() : "Unknown"; }
    public String getStatus() { return application.getStatus(); }
    public String getJobRole() { return application.getJobRole(); }
    public Long getJobDriveId() { return application.getJobDriveId(); }
}