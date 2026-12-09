package com.blockhire.desktop.service;

import com.blockhire.desktop.model.ApplicationRequest;
import com.blockhire.desktop.model.ApplicationStatusUpdateRequest;
import com.blockhire.desktop.model.JobApplicationDTO;

import java.util.List;

public class ApplicationService {
    private final ApiService api = new ApiService();

    public JobApplicationDTO apply(ApplicationRequest request) {
        return api.post("/applications", request, JobApplicationDTO.class);
    }

    public List<JobApplicationDTO> getByStudent(Long studentId) {
        return api.getList("/applications/student/" + studentId, JobApplicationDTO.class);
    }

    public List<JobApplicationDTO> getByDrive(Long driveId) {
        return api.getList("/applications/drive/" + driveId, JobApplicationDTO.class);
    }

    public List<JobApplicationDTO> getAll() {
        return api.getList("/admin/applications", JobApplicationDTO.class);
    }

    public JobApplicationDTO updateStatus(Long applicationId, String status) {
        return api.put("/applications/" + applicationId + "/status",
                new ApplicationStatusUpdateRequest(status), JobApplicationDTO.class);
    }

    public JobApplicationDTO approve(Long applicationId) {
        return api.put("/admin/applications/" + applicationId + "/approve", new Object(), JobApplicationDTO.class);
    }
}