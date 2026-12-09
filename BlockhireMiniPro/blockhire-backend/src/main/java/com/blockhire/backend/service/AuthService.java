package com.blockhire.backend.service;

import com.blockhire.backend.dto.AuthResponse;
import com.blockhire.backend.dto.LoginRequest;
import com.blockhire.backend.dto.RegisterRequest;
import com.blockhire.backend.entity.Student;
import com.blockhire.backend.entity.User;
import com.blockhire.backend.entity.enums.Role;
import com.blockhire.backend.exception.ApiException;
import com.blockhire.backend.repository.CompanyRepository;
import com.blockhire.backend.repository.StudentRepository;
import com.blockhire.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       StudentRepository studentRepository,
                       CompanyRepository companyRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ApiException("Password and confirm password do not match", HttpStatus.BAD_REQUEST);
        }

        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ApiException("An account with this email already exists", HttpStatus.CONFLICT);
        }

        Role role;
        try {
            role = Role.valueOf(request.getRole().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ApiException("Invalid role. Must be STUDENT, COMPANY or ADMIN", HttpStatus.BAD_REQUEST);
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);

        User savedUser = userRepository.save(user);

        AuthResponse response = new AuthResponse(savedUser);

        if (role == Role.STUDENT) {
            Student student = new Student();
            student.setUser(savedUser);
            Student savedStudent = studentRepository.save(student);
            response.setProfileId(savedStudent.getId());
        }
        // COMPANY: no profile row yet. The company user calls
        // POST /api/companies after registering to create their profile
        // (companyName, industry, etc. aren't part of the register form).
        // profileId will populate automatically on their next login.

        return response;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        String normalizedEmail = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ApiException("Invalid email or password", HttpStatus.UNAUTHORIZED));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ApiException("Invalid email or password", HttpStatus.UNAUTHORIZED);
        }

        AuthResponse response = new AuthResponse(user);

        if (user.getRole() == Role.STUDENT) {
            studentRepository.findByUserId(user.getId())
                    .ifPresent(student -> response.setProfileId(student.getId()));
        } else if (user.getRole() == Role.COMPANY) {
            companyRepository.findByUserId(user.getId())
                    .ifPresent(company -> response.setProfileId(company.getId()));
        }

        return response;
    }
}