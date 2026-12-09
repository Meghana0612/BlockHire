package com.blockhire.backend.controller.admin;

import com.blockhire.backend.dto.ApiResponse;
import com.blockhire.backend.dto.StudentDTO;
import com.blockhire.backend.service.StudentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Admin-only read view of all students. Profile editing stays on the
 * student-facing PUT /api/students/{id} endpoint (Phase 4) — admins
 * viewing the full list doesn't require a separate write path here.
 */
@RestController
@RequestMapping("/api/admin/students")
public class AdminStudentController {

    private final StudentService studentService;

    public AdminStudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public ApiResponse<List<StudentDTO>> getAll() {
        return ApiResponse.success(studentService.getAll());
    }
}