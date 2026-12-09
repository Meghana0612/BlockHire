package com.blockhire.backend.controller.admin;

import com.blockhire.backend.dto.ApiResponse;
import com.blockhire.backend.dto.CompanyCreateRequest;
import com.blockhire.backend.dto.CompanyDTO;
import com.blockhire.backend.dto.CompanyUpdateRequest;
import com.blockhire.backend.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin management of companies. Delegates to CompanyService (Phase 5)
 * so the validation rules (duplicate profile checks, etc.) live in one
 * place — only the URL namespace and controller are admin-specific.
 */
@RestController
@RequestMapping("/api/admin/companies")
public class AdminCompanyController {

    private final CompanyService companyService;

    public AdminCompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    public ApiResponse<List<CompanyDTO>> getAll() {
        return ApiResponse.success(companyService.getAll());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CompanyDTO>> create(@Valid @RequestBody CompanyCreateRequest request) {
        CompanyDTO dto = companyService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Company created", dto));
    }

    @PutMapping("/{id}")
    public ApiResponse<CompanyDTO> update(@PathVariable Long id, @Valid @RequestBody CompanyUpdateRequest request) {
        return ApiResponse.success("Company updated", companyService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        companyService.delete(id);
        return ApiResponse.success("Company deleted", null);
    }
}