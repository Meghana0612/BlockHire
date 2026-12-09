package com.blockhire.backend.service;

import com.blockhire.backend.dto.StudentDTO;
import com.blockhire.backend.dto.StudentUpdateRequest;
import com.blockhire.backend.entity.Student;
import com.blockhire.backend.exception.ApiException;
import com.blockhire.backend.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public StudentDTO getById(Long id) {
        Student student = findOrThrow(id);
        return new StudentDTO(student);
    }

    /** Used by the admin "manage students" screen. */
    @Transactional(readOnly = true)
    public List<StudentDTO> getAll() {
        return studentRepository.findAll().stream()
                .map(StudentDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentDTO updateProfile(Long id, StudentUpdateRequest request) {
        Student student = findOrThrow(id);

        String rollNumber = request.getRollNumber().trim();
        if (studentRepository.existsByRollNumberAndIdNot(rollNumber, id)) {
            throw new ApiException("Roll number is already in use by another student", HttpStatus.CONFLICT);
        }

        student.setRollNumber(rollNumber);
        student.setBranch(request.getBranch().trim());
        student.setCgpa(request.getCgpa());
        student.setBacklogs(request.getBacklogs());
        student.setPhone(request.getPhone());

        if (request.getWalletAddress() != null && !request.getWalletAddress().isBlank()) {
            student.getUser().setWalletAddress(request.getWalletAddress().trim());
        }

        Student saved = studentRepository.save(student);
        return new StudentDTO(saved);
    }

    private Student findOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ApiException("Student not found with id: " + id, HttpStatus.NOT_FOUND));
    }
}