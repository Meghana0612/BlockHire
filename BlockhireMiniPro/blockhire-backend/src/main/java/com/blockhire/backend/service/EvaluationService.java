package com.blockhire.backend.service;

import com.blockhire.backend.dto.EvaluationCreateRequest;
import com.blockhire.backend.dto.EvaluationDTO;
import com.blockhire.backend.entity.Evaluation;
import com.blockhire.backend.entity.JobApplication;
import com.blockhire.backend.entity.enums.Recommendation;
import com.blockhire.backend.exception.ApiException;
import com.blockhire.backend.repository.EvaluationRepository;
import com.blockhire.backend.repository.JobApplicationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final JobApplicationRepository applicationRepository;

    public EvaluationService(EvaluationRepository evaluationRepository,
                             JobApplicationRepository applicationRepository) {
        this.evaluationRepository = evaluationRepository;
        this.applicationRepository = applicationRepository;
    }

    @Transactional
    public EvaluationDTO create(EvaluationCreateRequest request) {
        JobApplication application = applicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new ApiException("Application not found", HttpStatus.NOT_FOUND));

        Recommendation recommendation = null;
        if (request.getRecommendation() != null && !request.getRecommendation().isBlank()) {
            try {
                recommendation = Recommendation.valueOf(request.getRecommendation().trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new ApiException(
                        "Invalid recommendation. Must be STRONG_HIRE, HIRE, NO_HIRE or STRONG_NO_HIRE",
                        HttpStatus.BAD_REQUEST);
            }
        }

        Evaluation evaluation = new Evaluation();
        evaluation.setApplication(application);
        evaluation.setTechnicalScore(request.getTechnicalScore());
        evaluation.setCommunicationScore(request.getCommunicationScore());
        evaluation.setOverallScore(request.getOverallScore());
        evaluation.setRemarks(request.getRemarks());
        evaluation.setRecommendation(recommendation);

        Evaluation saved = evaluationRepository.save(evaluation);
        return new EvaluationDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<EvaluationDTO> getByApplication(Long applicationId) {
        if (!applicationRepository.existsById(applicationId)) {
            throw new ApiException("Application not found", HttpStatus.NOT_FOUND);
        }
        return evaluationRepository.findByApplicationId(applicationId).stream()
                .map(EvaluationDTO::new)
                .collect(Collectors.toList());
    }
}