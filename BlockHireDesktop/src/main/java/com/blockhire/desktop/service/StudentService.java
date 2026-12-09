package com.blockhire.desktop.service;

import com.blockhire.desktop.model.DocumentDTO;
import com.blockhire.desktop.model.StudentDTO;
import com.blockhire.desktop.model.StudentUpdateRequest;

import java.io.File;
import java.util.List;

public class StudentService {
    private final ApiService api = new ApiService();

    public StudentDTO getById(Long id) {
        return api.get("/students/" + id, StudentDTO.class);
    }

    public StudentDTO updateProfile(Long id, StudentUpdateRequest request) {
        return api.put("/students/" + id, request, StudentDTO.class);
    }

    public List<StudentDTO> getAll() {
        return api.getList("/admin/students", StudentDTO.class);
    }

    public DocumentDTO uploadResume(Long studentId, File file) {
        return api.uploadFile("/students/" + studentId + "/resume", file, DocumentDTO.class);
    }

    public DocumentDTO getResume(Long studentId) {
        return api.get("/students/" + studentId + "/resume", DocumentDTO.class);
    }

    public byte[] downloadResumeFile(Long studentId) {
        return api.getBytes("/students/" + studentId + "/resume/file");
    }

    public DocumentDTO uploadCertificate(Long studentId, File file) {
        return api.uploadFile("/students/" + studentId + "/certificate", file, DocumentDTO.class);
    }

    public DocumentDTO getCertificate(Long studentId) {
        return api.get("/students/" + studentId + "/certificate", DocumentDTO.class);
    }

    public byte[] downloadCertificateFile(Long studentId) {
        return api.getBytes("/students/" + studentId + "/certificate/file");
    }
}