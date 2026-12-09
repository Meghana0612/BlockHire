package com.blockhire.backend.service;

import com.blockhire.backend.dto.JobDriveCreateRequest;
import com.blockhire.backend.dto.JobDriveDTO;
import com.blockhire.backend.dto.JobDriveUpdateRequest;
import com.blockhire.backend.entity.Company;
import com.blockhire.backend.entity.JobDrive;
import com.blockhire.backend.entity.enums.DriveStatus;
import com.blockhire.backend.exception.ApiException;
import com.blockhire.backend.repository.CompanyRepository;
import com.blockhire.backend.repository.JobDriveRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class JobDriveService {

    private final JobDriveRepository jobDriveRepository;
    private final CompanyRepository companyRepository;

    public JobDriveService(JobDriveRepository jobDriveRepository, CompanyRepository companyRepository) {
        this.jobDriveRepository = jobDriveRepository;
        this.companyRepository = companyRepository;
    }

    @Transactional(readOnly = true)
    public List<JobDriveDTO> getAll() {
        return jobDriveRepository.findAll().stream()
                .map(JobDriveDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public JobDriveDTO getById(Long id) {
        return new JobDriveDTO(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<JobDriveDTO> getActiveDrives() {
        return jobDriveRepository
                .findByDriveStatusAndDeadlineGreaterThanEqual(DriveStatus.ACTIVE, LocalDate.now())
                .stream()
                .map(JobDriveDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional
    public JobDriveDTO create(JobDriveCreateRequest request) {
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ApiException("Company not found", HttpStatus.NOT_FOUND));

        JobDrive drive = new JobDrive();
        drive.setCompany(company);
        applyFields(drive, request.getJobRole(), request.getJobDescription(), request.getMinCgpa(),
                request.getEligibleBranches(), request.getMaxBacklogs(), request.getPackageLpa(),
                request.getLocation(), request.getDeadline());

        drive.setDriveStatus(parseStatusOrDefault(request.getDriveStatus(), DriveStatus.UPCOMING));

        JobDrive saved = jobDriveRepository.save(drive);
        return new JobDriveDTO(saved);
    }

    @Transactional
    public JobDriveDTO update(Long id, JobDriveUpdateRequest request) {
        JobDrive drive = findOrThrow(id);

        applyFields(drive, request.getJobRole(), request.getJobDescription(), request.getMinCgpa(),
                request.getEligibleBranches(), request.getMaxBacklogs(), request.getPackageLpa(),
                request.getLocation(), request.getDeadline());

        drive.setDriveStatus(parseStatusOrDefault(request.getDriveStatus(), drive.getDriveStatus()));

        JobDrive saved = jobDriveRepository.save(drive);
        return new JobDriveDTO(saved);
    }

    @Transactional
    public void delete(Long id) {
        JobDrive drive = findOrThrow(id);
        jobDriveRepository.delete(drive);
    }

    private void applyFields(JobDrive drive, String jobRole, String jobDescription, Double minCgpa,
                             String eligibleBranches, Integer maxBacklogs, Double packageLpa,
                             String location, LocalDate deadline) {
        drive.setJobRole(jobRole.trim());
        drive.setJobDescription(jobDescription);
        drive.setMinCgpa(minCgpa);
        drive.setEligibleBranches(eligibleBranches.trim());
        drive.setMaxBacklogs(maxBacklogs);
        drive.setPackageLpa(packageLpa);
        drive.setLocation(location);
        drive.setDeadline(deadline);
    }

    private DriveStatus parseStatusOrDefault(String raw, DriveStatus fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return DriveStatus.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ApiException("Invalid drive status. Must be UPCOMING, ACTIVE or CLOSED", HttpStatus.BAD_REQUEST);
        }
    }

    private JobDrive findOrThrow(Long id) {
        return jobDriveRepository.findById(id)
                .orElseThrow(() -> new ApiException("Job drive not found with id: " + id, HttpStatus.NOT_FOUND));
    }
}