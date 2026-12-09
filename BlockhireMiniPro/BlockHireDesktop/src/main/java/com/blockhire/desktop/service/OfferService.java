package com.blockhire.desktop.service;

import com.blockhire.desktop.model.OfferCreateRequest;
import com.blockhire.desktop.model.OfferDTO;

import java.util.List;

public class OfferService {
    private final ApiService api = new ApiService();

    public OfferDTO create(OfferCreateRequest request) {
        return api.post("/offers", request, OfferDTO.class);
    }

    public List<OfferDTO> getByApplication(Long applicationId) {
        return api.getList("/offers/application/" + applicationId, OfferDTO.class);
    }
}