package com.blockhire.desktop.model;

import java.time.LocalDate;

public class OfferCreateRequest {
    private Long applicationId;
    private LocalDate offerDate;
    private Double packageOffered;
    private String position;

    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }
    public LocalDate getOfferDate() { return offerDate; }
    public void setOfferDate(LocalDate offerDate) { this.offerDate = offerDate; }
    public Double getPackageOffered() { return packageOffered; }
    public void setPackageOffered(Double packageOffered) { this.packageOffered = packageOffered; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
}