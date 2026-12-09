package com.blockhire.backend.repository;

import com.blockhire.backend.entity.JobDrive;
import com.blockhire.backend.entity.enums.DriveStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface JobDriveRepository extends JpaRepository<JobDrive, Long> {
    List<JobDrive> findByCompanyId(Long companyId);
    List<JobDrive> findByDriveStatus(DriveStatus driveStatus);
    List<JobDrive> findByDriveStatusAndDeadlineGreaterThanEqual(DriveStatus driveStatus, LocalDate date);
    long countByDriveStatus(DriveStatus driveStatus);
}