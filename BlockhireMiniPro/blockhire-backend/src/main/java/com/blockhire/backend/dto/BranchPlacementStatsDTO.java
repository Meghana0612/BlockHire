package com.blockhire.backend.dto;

public class BranchPlacementStatsDTO {

    private String branch;
    private long totalStudents;
    private long placedStudents;
    private double placementPercentage;

    public BranchPlacementStatsDTO() {
    }

    public BranchPlacementStatsDTO(String branch, long totalStudents, long placedStudents) {
        this.branch = branch;
        this.totalStudents = totalStudents;
        this.placedStudents = placedStudents;
        this.placementPercentage = totalStudents == 0
                ? 0.0
                : Math.round((placedStudents * 10000.0) / totalStudents) / 100.0;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getPlacedStudents() {
        return placedStudents;
    }

    public void setPlacedStudents(long placedStudents) {
        this.placedStudents = placedStudents;
    }

    public double getPlacementPercentage() {
        return placementPercentage;
    }

    public void setPlacementPercentage(double placementPercentage) {
        this.placementPercentage = placementPercentage;
    }
}