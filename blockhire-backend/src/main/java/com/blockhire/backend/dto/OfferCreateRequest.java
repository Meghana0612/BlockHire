package com.blockhire.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class OfferCreateRequest {

    @NotNull(message = "Application ID is required")
    private Long applicationId;

    @NotNull(message = "Offer date is required")
    private LocalDate offerDate;

    @NotNull(message = "Package is required")
    @DecimalMin(value = "0.0", message = "Package cannot be negative")
    private Double packageOffered;

    @NotBlank(message = "Position is required")
    private String position;

    public OfferCreateRequest() {
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public LocalDate getOfferDate() {
        return offerDate;
    }

    public void setOfferDate(LocalDate offerDate) {
        this.offerDate = offerDate;
    }

    public Double getPackageOffered() {
        return packageOffered;
    }

    public void setPackageOffered(Double packageOffered) {
        this.packageOffered = packageOffered;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }
}