package com.blockhire.backend.controller;

import com.blockhire.backend.dto.ApiResponse;
import com.blockhire.backend.dto.OfferCreateRequest;
import com.blockhire.backend.dto.OfferDTO;
import com.blockhire.backend.service.OfferService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/offers")
public class OfferController {

    private final OfferService offerService;

    public OfferController(OfferService offerService) {
        this.offerService = offerService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OfferDTO>> create(@Valid @RequestBody OfferCreateRequest request) {
        OfferDTO dto = offerService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Offer generated", dto));
    }

    @GetMapping("/application/{applicationId}")
    public ResponseEntity<ApiResponse<List<OfferDTO>>> getByApplication(@PathVariable Long applicationId) {
        return ResponseEntity.ok(ApiResponse.success(offerService.getByApplication(applicationId)));
    }
}