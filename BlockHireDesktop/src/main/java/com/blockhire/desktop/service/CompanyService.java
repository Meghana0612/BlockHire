package com.blockhire.desktop.service;

import com.blockhire.desktop.model.CompanyCreateRequest;
import com.blockhire.desktop.model.CompanyDTO;
import com.blockhire.desktop.model.CompanyUpdateRequest;

import java.util.List;

public class CompanyService {
    private final ApiService api = new ApiService();

    public List<CompanyDTO> getAll() {
        return api.getList("/companies", CompanyDTO.class);
    }

    public CompanyDTO getById(Long id) {
        return api.get("/companies/" + id, CompanyDTO.class);
    }

    public CompanyDTO create(CompanyCreateRequest request) {
        return api.post("/companies", request, CompanyDTO.class);
    }

    public CompanyDTO update(Long id, CompanyUpdateRequest request) {
        return api.put("/companies/" + id, request, CompanyDTO.class);
    }

    public void delete(Long id) {
        api.delete("/companies/" + id);
    }
}