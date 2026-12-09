package com.blockhire.desktop.service;

import com.blockhire.desktop.model.InterviewCreateRequest;
import com.blockhire.desktop.model.InterviewDTO;

import java.util.List;

public class InterviewService {
    private final ApiService api = new ApiService();

    public InterviewDTO create(InterviewCreateRequest request) {
        return api.post("/interviews", request, InterviewDTO.class);
    }

    public List<InterviewDTO> getByApplication(Long applicationId) {
        return api.getList("/interviews/application/" + applicationId, InterviewDTO.class);
    }
}