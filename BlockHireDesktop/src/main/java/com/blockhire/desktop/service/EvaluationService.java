package com.blockhire.desktop.service;

import com.blockhire.desktop.model.EvaluationCreateRequest;
import com.blockhire.desktop.model.EvaluationDTO;

import java.util.List;

public class EvaluationService {
    private final ApiService api = new ApiService();

    public EvaluationDTO create(EvaluationCreateRequest request) {
        return api.post("/evaluations", request, EvaluationDTO.class);
    }

    public List<EvaluationDTO> getByApplication(Long applicationId) {
        return api.getList("/evaluations/application/" + applicationId, EvaluationDTO.class);
    }
}