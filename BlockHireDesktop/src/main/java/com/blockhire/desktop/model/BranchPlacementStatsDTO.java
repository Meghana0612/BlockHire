package com.blockhire.desktop.model;

public class BranchPlacementStatsDTO {
    private String branch;
    private long totalStudents;
    private long placedStudents;
    private double placementPercentage;

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }
    public long getPlacedStudents() { return placedStudents; }
    public void setPlacedStudents(long placedStudents) { this.placedStudents = placedStudents; }
    public double getPlacementPercentage() { return placementPercentage; }
    public void setPlacementPercentage(double placementPercentage) { this.placementPercentage = placementPercentage; }
}