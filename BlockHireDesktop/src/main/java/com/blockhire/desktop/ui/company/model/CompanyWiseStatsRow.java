package com.blockhire.desktop.ui.admin.model;

public class CompanyWiseStatsRow {
    private final String companyName;
    private final long totalApplications;
    private final long selected;
    private final long hired;

    public CompanyWiseStatsRow(String companyName, long totalApplications, long selected, long hired) {
        this.companyName = companyName;
        this.totalApplications = totalApplications;
        this.selected = selected;
        this.hired = hired;
    }

    public String getCompanyName() { return companyName; }
    public long getTotalApplications() { return totalApplications; }
    public long getSelected() { return selected; }
    public long getHired() { return hired; }
}