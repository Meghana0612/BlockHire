package com.blockhire.backend.dto;

import com.blockhire.backend.entity.Offer;
import com.blockhire.backend.entity.enums.OfferStatus;

import java.time.LocalDate;

public class OfferDTO {

    private Long id;
    private Long applicationId;
    private LocalDate offerDate;
    private Double packageOffered;
    private String position;
    private OfferStatus offerStatus;

    public OfferDTO() {
    }

    public OfferDTO(Offer offer) {
        this.id = offer.getId();
        if (offer.getApplication() != null) {
            this.applicationId = offer.getApplication().getId();
        }
        this.offerDate = offer.getOfferDate();
        this.packageOffered = offer.getPackageOffered();
        this.position = offer.getPosition();
        this.offerStatus = offer.getOfferStatus();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public OfferStatus getOfferStatus() {
        return offerStatus;
    }

    public void setOfferStatus(OfferStatus offerStatus) {
        this.offerStatus = offerStatus;
    }
}