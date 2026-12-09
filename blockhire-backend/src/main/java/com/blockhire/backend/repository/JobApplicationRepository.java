package com.blockhire.backend.repository;

import com.blockhire.backend.entity.JobApplication;
import com.blockhire.backend.entity.Student;
import com.blockhire.backend.entity.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByStudentId(Long studentId);
    List<JobApplication> findByJobDriveId(Long jobDriveId);
    List<JobApplication> findByStatus(ApplicationStatus status);
    Optional<JobApplication> findByStudentIdAndJobDriveId(Long studentId, Long jobDriveId);
    boolean existsByStudentIdAndJobDriveId(Long studentId, Long jobDriveId);

    /**
     * Counts distinct students, not applications, so a student who
     * somehow reaches SELECTED/HIRED status on more than one application
     * is still only counted once — matches what the admin dashboard
     * literally means by "selected students" / "hired students".
     */
    @Query("SELECT COUNT(DISTINCT a.student.id) FROM JobApplication a WHERE a.status = :status")
    long countDistinctStudentsByStatus(@Param("status") ApplicationStatus status);

    @Query("SELECT DISTINCT a.student FROM JobApplication a WHERE a.status = :status")
    List<Student> findDistinctStudentsByStatus(@Param("status") ApplicationStatus status);
}