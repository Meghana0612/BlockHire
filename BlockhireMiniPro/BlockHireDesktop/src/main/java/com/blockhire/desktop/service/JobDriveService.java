package com.blockhire.desktop.service;

import com.blockhire.desktop.model.JobDriveCreateRequest;
import com.blockhire.desktop.model.JobDriveDTO;
import com.blockhire.desktop.model.JobDriveUpdateRequest;

import java.util.List;

public class JobDriveService {
    private final ApiService api = new ApiService();

    public List<JobDriveDTO> getAll() {
        return api.getList("/job-drives", JobDriveDTO.class);
    }

    public List<JobDriveDTO> getActive() {
        return api.getList("/job-drives/active", JobDriveDTO.class);
    }

    public JobDriveDTO getById(Long id) {
        return api.get("/job-drives/" + id, JobDriveDTO.class);
    }

    public JobDriveDTO create(JobDriveCreateRequest request) {
        return api.post("/job-drives", request, JobDriveDTO.class);
    }

    public JobDriveDTO update(Long id, JobDriveUpdateRequest request) {
        return api.put("/job-drives/" + id, request, JobDriveDTO.class);
    }

    public void delete(Long id) {
        api.delete("/job-drives/" + id);
    }
}