package com.blockhire.backend.service;

import com.blockhire.backend.dto.OfferCreateRequest;
import com.blockhire.backend.dto.OfferDTO;
import com.blockhire.backend.entity.JobApplication;
import com.blockhire.backend.entity.Offer;
import com.blockhire.backend.entity.enums.ApplicationStatus;
import com.blockhire.backend.exception.ApiException;
import com.blockhire.backend.repository.JobApplicationRepository;
import com.blockhire.backend.repository.OfferRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class OfferService {

    private final OfferRepository offerRepository;
    private final JobApplicationRepository applicationRepository;

    public OfferService(OfferRepository offerRepository, JobApplicationRepository applicationRepository) {
        this.offerRepository = offerRepository;
        this.applicationRepository = applicationRepository;
    }

    @Transactional
    public OfferDTO create(OfferCreateRequest request) {
        JobApplication application = applicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new ApiException("Application not found", HttpStatus.NOT_FOUND));

        if (offerRepository.findByApplicationId(application.getId()).isPresent()) {
            throw new ApiException("An offer has already been generated for this application", HttpStatus.CONFLICT);
        }

        Offer offer = new Offer();
        offer.setApplication(application);
        offer.setOfferDate(request.getOfferDate());
        offer.setPackageOffered(request.getPackageOffered());
        offer.setPosition(request.getPosition().trim());
        // offerStatus defaults to GENERATED via entity default

        Offer saved = offerRepository.save(offer);

        // Generating an offer is the natural trigger to move the
        // application into the OFFERED stage.
        application.setStatus(ApplicationStatus.OFFERED);
        applicationRepository.save(application);

        return new OfferDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<OfferDTO> getByApplication(Long applicationId) {
        if (!applicationRepository.existsById(applicationId)) {
            throw new ApiException("Application not found", HttpStatus.NOT_FOUND);
        }
        return offerRepository.findByApplicationId(applicationId)
                .map(offer -> Collections.singletonList(new OfferDTO(offer)))
                .orElseGet(Collections::emptyList);
    }
}