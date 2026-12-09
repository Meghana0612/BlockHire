package com.blockhire.desktop.model;

public class AdminDashboardDTO {
    private long totalStudents;
    private long totalCompanies;
    private long activeJobDrives;
    private long totalApplications;
    private long selectedStudents;
    private long hiredStudents;

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }
    public long getTotalCompanies() { return totalCompanies; }
    public void setTotalCompanies(long totalCompanies) { this.totalCompanies = totalCompanies; }
    public long getActiveJobDrives() { return activeJobDrives; }
    public void setActiveJobDrives(long activeJobDrives) { this.activeJobDrives = activeJobDrives; }
    public long getTotalApplications() { return totalApplications; }
    public void setTotalApplications(long totalApplications) { this.totalApplications = totalApplications; }
    public long getSelectedStudents() { return selectedStudents; }
    public void setSelectedStudents(long selectedStudents) { this.selectedStudents = selectedStudents; }
    public long getHiredStudents() { return hiredStudents; }
    public void setHiredStudents(long hiredStudents) { this.hiredStudents = hiredStudents; }
}