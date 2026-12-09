package com.blockhire.backend.dto;

import com.blockhire.backend.entity.Company;

public class CompanyDTO {

    private Long id;
    private Long userId;
    private String companyName;
    private String email;
    private String description;
    private String website;
    private String industry;
    private String location;

    public CompanyDTO() {
    }

    public CompanyDTO(Company company) {
        this.id = company.getId();
        if (company.getUser() != null) {
            this.userId = company.getUser().getId();
            this.email = company.getUser().getEmail();
        }
        this.companyName = company.getCompanyName();
        this.description = company.getDescription();
        this.website = company.getWebsite();
        this.industry = company.getIndustry();
        this.location = company.getLocation();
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

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {

        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}