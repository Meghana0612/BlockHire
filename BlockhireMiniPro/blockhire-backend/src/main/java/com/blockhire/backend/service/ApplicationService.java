package com.blockhire.backend.service;

import com.blockhire.backend.dto.ApplicationRequest;
import com.blockhire.backend.dto.ApplicationStatusUpdateRequest;
import com.blockhire.backend.dto.JobApplicationDTO;
import com.blockhire.backend.entity.JobApplication;
import com.blockhire.backend.entity.JobDrive;
import com.blockhire.backend.entity.Student;
import com.blockhire.backend.entity.enums.ApplicationStatus;
import com.blockhire.backend.entity.enums.DriveStatus;
import com.blockhire.backend.exception.ApiException;
import com.blockhire.backend.repository.JobApplicationRepository;
import com.blockhire.backend.repository.JobDriveRepository;
import com.blockhire.backend.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final JobDriveRepository jobDriveRepository;

    public ApplicationService(JobApplicationRepository applicationRepository,
                              StudentRepository studentRepository,
                              JobDriveRepository jobDriveRepository) {
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.jobDriveRepository = jobDriveRepository;
    }

    @Transactional
    public JobApplicationDTO apply(ApplicationRequest request) {

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ApiException("Student not found", HttpStatus.NOT_FOUND));

        JobDrive drive = jobDriveRepository.findById(request.getJobDriveId())
                .orElseThrow(() -> new ApiException("Job drive not found", HttpStatus.NOT_FOUND));

        if (applicationRepository.existsByStudentIdAndJobDriveId(student.getId(), drive.getId())) {
            throw new ApiException("You have already applied to this job drive", HttpStatus.CONFLICT);
        }

        if (drive.getDriveStatus() != DriveStatus.ACTIVE) {
            throw new ApiException("This job drive is not currently open for applications", HttpStatus.BAD_REQUEST);
        }

        if (drive.getDeadline().isBefore(LocalDate.now())) {
            throw new ApiException("The application deadline for this drive has passed", HttpStatus.BAD_REQUEST);
        }

        checkEligibility(student, drive);

        JobApplication application = new JobApplication();
        application.setStudent(student);
        application.setJobDrive(drive);

        JobApplication saved = applicationRepository.save(application);
        return new JobApplicationDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<JobApplicationDTO> getByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ApiException("Student not found", HttpStatus.NOT_FOUND);
        }
        return applicationRepository.findByStudentId(studentId).stream()
                .sorted(Comparator.comparing(JobApplication::getApplicationDate).reversed())
                .map(JobApplicationDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<JobApplicationDTO> getByDrive(Long driveId) {
        if (!jobDriveRepository.existsById(driveId)) {
            throw new ApiException("Job drive not found", HttpStatus.NOT_FOUND);
        }
        return applicationRepository.findByJobDriveId(driveId).stream()
                .sorted(Comparator.comparing(JobApplication::getApplicationDate).reversed())
                .map(JobApplicationDTO::new)
                .collect(Collectors.toList());
    }

    /** Used by the admin "monitor all applications" screen. */
    @Transactional(readOnly = true)
    public List<JobApplicationDTO> getAll() {
        return applicationRepository.findAll().stream()
                .sorted(Comparator.comparing(JobApplication::getApplicationDate).reversed())
                .map(JobApplicationDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional
    public JobApplicationDTO updateStatus(Long applicationId, ApplicationStatusUpdateRequest request) {
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApiException("Application not found", HttpStatus.NOT_FOUND));

        ApplicationStatus status;
        try {
            status = ApplicationStatus.valueOf(request.getStatus().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ApiException(
                    "Invalid status. Must be one of: APPLIED, SHORTLISTED, INTERVIEW, SELECTED, REJECTED, OFFERED, HIRED",
                    HttpStatus.BAD_REQUEST);
        }

        application.setStatus(status);
        JobApplication saved = applicationRepository.save(application);
        return new JobApplicationDTO(saved);
    }

    /**
     * Admin final approval step: confirms a candidate who has been
     * OFFERED is now formally placed (HIRED). Only OFFERED applications
     * can be approved — this is the placement officer's sign-off, not a
     * shortcut past the recruitment pipeline.
     */
    @Transactional
    public JobApplicationDTO approve(Long applicationId) {
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApiException("Application not found", HttpStatus.NOT_FOUND));

        if (application.getStatus() != ApplicationStatus.OFFERED) {
            throw new ApiException(
                    "Only applications with status OFFERED can be approved for placement. Current status: "
                            + application.getStatus(),
                    HttpStatus.BAD_REQUEST);
        }

        application.setStatus(ApplicationStatus.HIRED);
        JobApplication saved = applicationRepository.save(application);
        return new JobApplicationDTO(saved);
    }

    private void checkEligibility(Student student, JobDrive drive) {

        if (student.getCgpa() == null || student.getBranch() == null) {
            throw new ApiException(
                    "Please complete your profile (branch and CGPA) before applying",
                    HttpStatus.BAD_REQUEST);
        }

        if (student.getCgpa() < drive.getMinCgpa()) {
            throw new ApiException(
                    String.format("You are not eligible: minimum CGPA required is %.2f", drive.getMinCgpa()),
                    HttpStatus.BAD_REQUEST);
        }

        if (student.getBacklogs() > drive.getMaxBacklogs()) {
            throw new ApiException(
                    String.format("You are not eligible: maximum backlogs allowed is %d", drive.getMaxBacklogs()),
                    HttpStatus.BAD_REQUEST);
        }

        boolean branchEligible = Arrays.stream(drive.getEligibleBranches().split(","))
                .map(String::trim)
                .anyMatch(b -> b.equalsIgnoreCase(student.getBranch().trim()));

        if (!branchEligible) {
            throw new ApiException(
                    "You are not eligible: your branch is not among the eligible branches for this drive",
                    HttpStatus.BAD_REQUEST);
        }
    }
}