package com.blockhire.backend.service;

import com.blockhire.backend.dto.InterviewCreateRequest;
import com.blockhire.backend.dto.InterviewDTO;
import com.blockhire.backend.entity.Interview;
import com.blockhire.backend.entity.JobApplication;
import com.blockhire.backend.entity.enums.ApplicationStatus;
import com.blockhire.backend.entity.enums.InterviewType;
import com.blockhire.backend.exception.ApiException;
import com.blockhire.backend.repository.InterviewRepository;
import com.blockhire.backend.repository.JobApplicationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final JobApplicationRepository applicationRepository;

    public InterviewService(InterviewRepository interviewRepository,
                            JobApplicationRepository applicationRepository) {
        this.interviewRepository = interviewRepository;
        this.applicationRepository = applicationRepository;
    }

    @Transactional
    public InterviewDTO create(InterviewCreateRequest request) {
        JobApplication application = applicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new ApiException("Application not found", HttpStatus.NOT_FOUND));

        InterviewType type;
        try {
            type = InterviewType.valueOf(request.getInterviewType().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ApiException("Invalid interview type. Must be ONLINE, OFFLINE or TELEPHONIC", HttpStatus.BAD_REQUEST);
        }

        Interview interview = new Interview();
        interview.setApplication(application);
        interview.setInterviewDate(request.getInterviewDate());
        interview.setInterviewType(type);
        interview.setInterviewer(request.getInterviewer().trim());
        interview.setLocation(request.getLocation());

        Interview saved = interviewRepository.save(interview);

        // Auto-advance the application into the INTERVIEW stage the first
        // time an interview is scheduled, unless it has already moved
        // further along the pipeline (e.g. SELECTED, REJECTED).
        if (application.getStatus() == ApplicationStatus.APPLIED
                || application.getStatus() == ApplicationStatus.SHORTLISTED) {
            application.setStatus(ApplicationStatus.INTERVIEW);
            applicationRepository.save(application);
        }

        return new InterviewDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<InterviewDTO> getByApplication(Long applicationId) {
        if (!applicationRepository.existsById(applicationId)) {
            throw new ApiException("Application not found", HttpStatus.NOT_FOUND);
        }
        return interviewRepository.findByApplicationId(applicationId).stream()
                .map(InterviewDTO::new)
                .collect(Collectors.toList());
    }
}