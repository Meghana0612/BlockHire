package com.blockhire.desktop.ui.admin.model;

import com.blockhire.desktop.model.CompanyDTO;

/**
 * Wraps CompanyDTO with a computed package range. Note: the backend's
 * Company entity has never stored a separate HR contact name (only the
 * account email since Phase 2), so the "HR" and "Email" columns both
 * show that same email rather than a fabricated contact name.
 */
public class CompanyRow {
    private final CompanyDTO company;
    private final String packageRange;

    public CompanyRow(CompanyDTO company, String packageRange) {
        this.company = company;
        this.packageRange = packageRange;
    }

    public CompanyDTO getCompany() { return company; }
    public String getCompanyName() { return company.getCompanyName(); }
    public String getHr() { return company.getEmail(); }
    public String getEmail() { return company.getEmail(); }
    public String getLocation() { return company.getLocation() != null ? company.getLocation() : "Not set"; }
    public String getPackageRange() { return packageRange; }
}