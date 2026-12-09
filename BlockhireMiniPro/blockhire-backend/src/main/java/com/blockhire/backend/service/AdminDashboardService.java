package com.blockhire.backend.service;

import com.blockhire.backend.dto.AdminDashboardDTO;
import com.blockhire.backend.dto.BranchPlacementStatsDTO;
import com.blockhire.backend.entity.Student;
import com.blockhire.backend.entity.enums.ApplicationStatus;
import com.blockhire.backend.entity.enums.DriveStatus;
import com.blockhire.backend.repository.CompanyRepository;
import com.blockhire.backend.repository.JobApplicationRepository;
import com.blockhire.backend.repository.JobDriveRepository;
import com.blockhire.backend.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminDashboardService {

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final JobDriveRepository jobDriveRepository;
    private final JobApplicationRepository applicationRepository;

    public AdminDashboardService(StudentRepository studentRepository,
                                 CompanyRepository companyRepository,
                                 JobDriveRepository jobDriveRepository,
                                 JobApplicationRepository applicationRepository) {
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.jobDriveRepository = jobDriveRepository;
        this.applicationRepository = applicationRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardDTO getDashboard() {
        long totalStudents = studentRepository.count();
        long totalCompanies = companyRepository.count();
        long activeJobDrives = jobDriveRepository.countByDriveStatus(DriveStatus.ACTIVE);
        long totalApplications = applicationRepository.count();
        long selectedStudents = applicationRepository.countDistinctStudentsByStatus(ApplicationStatus.SELECTED);
        long hiredStudents = applicationRepository.countDistinctStudentsByStatus(ApplicationStatus.HIRED);

        return new AdminDashboardDTO(
                totalStudents, totalCompanies, activeJobDrives,
                totalApplications, selectedStudents, hiredStudents);
    }

    /**
     * Branch-wise placement statistics: for each branch that has at
     * least one student, how many total students vs. how many have
     * reached HIRED status on any application.
     */
    @Transactional(readOnly = true)
    public List<BranchPlacementStatsDTO> getBranchWisePlacementStats() {

        List<Student> allStudents = studentRepository.findAll();

        Map<String, Long> totalsByBranch = allStudents.stream()
                .filter(s -> s.getBranch() != null && !s.getBranch().isBlank())
                .collect(Collectors.groupingBy(
                        s -> s.getBranch().trim(),
                        Collectors.counting()));

        List<Student> hiredStudents = applicationRepository.findDistinctStudentsByStatus(ApplicationStatus.HIRED);

        Map<String, Long> placedByBranch = hiredStudents.stream()
                .filter(s -> s.getBranch() != null && !s.getBranch().isBlank())
                .collect(Collectors.groupingBy(
                        s -> s.getBranch().trim(),
                        Collectors.counting()));

        List<BranchPlacementStatsDTO> result = new ArrayList<>();
        for (Map.Entry<String, Long> entry : totalsByBranch.entrySet()) {
            String branch = entry.getKey();
            long total = entry.getValue();
            long placed = placedByBranch.getOrDefault(branch, 0L);
            result.add(new BranchPlacementStatsDTO(branch, total, placed));
        }

        result.sort((a, b) -> a.getBranch().compareToIgnoreCase(b.getBranch()));
        return result;
    }
}