package com.blockhire.desktop.ui.company.model;

import com.blockhire.desktop.model.JobApplicationDTO;
import com.blockhire.desktop.model.OfferDTO;

public class OfferRow {
    private final OfferDTO offer;
    private final JobApplicationDTO application;

    public OfferRow(OfferDTO offer, JobApplicationDTO application) {
        this.offer = offer;
        this.application = application;
    }

    public String getCandidateName() { return application.getStudentName(); }
    public String getPosition() { return offer.getPosition(); }
    public Double getPackageOffered() { return offer.getPackageOffered(); }
    public String getOfferDate() { return offer.getOfferDate() != null ? offer.getOfferDate().toString() : ""; }
    public String getOfferStatus() { return offer.getOfferStatus(); }
}