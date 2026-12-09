package com.blockhire.backend.repository;

import com.blockhire.backend.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserId(Long userId);
    Optional<Student> findByRollNumber(String rollNumber);
    boolean existsByRollNumber(String rollNumber);

    /** Used when updating a profile, to allow keeping one's own roll number */
    boolean existsByRollNumberAndIdNot(String rollNumber, Long id);
}