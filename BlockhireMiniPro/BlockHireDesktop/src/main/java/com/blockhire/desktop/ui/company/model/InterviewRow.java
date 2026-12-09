package com.blockhire.desktop.ui.company.model;

import com.blockhire.desktop.model.InterviewDTO;
import com.blockhire.desktop.model.JobApplicationDTO;

public class InterviewRow {
    private final InterviewDTO interview;
    private final JobApplicationDTO application;

    public InterviewRow(InterviewDTO interview, JobApplicationDTO application) {
        this.interview = interview;
        this.application = application;
    }

    public String getCandidateName() { return application.getStudentName(); }
    public String getJobRole() { return application.getJobRole(); }

    public String getDatePart() {
        return interview.getInterviewDate() != null ? interview.getInterviewDate().toLocalDate().toString() : "";
    }

    public String getTimePart() {
        return interview.getInterviewDate() != null ? interview.getInterviewDate().toLocalTime().toString() : "";
    }

    public String getInterviewType() { return interview.getInterviewType(); }
    public String getStatus() { return interview.getStatus(); }
}