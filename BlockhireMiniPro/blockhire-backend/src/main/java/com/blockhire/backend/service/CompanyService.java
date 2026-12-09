package com.blockhire.backend.service;

import com.blockhire.backend.dto.CompanyCreateRequest;
import com.blockhire.backend.dto.CompanyDTO;
import com.blockhire.backend.dto.CompanyUpdateRequest;
import com.blockhire.backend.entity.Company;
import com.blockhire.backend.entity.User;
import com.blockhire.backend.entity.enums.Role;
import com.blockhire.backend.exception.ApiException;
import com.blockhire.backend.repository.CompanyRepository;
import com.blockhire.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    public CompanyService(CompanyRepository companyRepository, UserRepository userRepository) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<CompanyDTO> getAll() {
        return companyRepository.findAll().stream()
                .map(CompanyDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CompanyDTO getById(Long id) {
        return new CompanyDTO(findOrThrow(id));
    }

    @Transactional
    public CompanyDTO create(CompanyCreateRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        if (user.getRole() != Role.COMPANY) {
            throw new ApiException("This user is not registered with the COMPANY role", HttpStatus.BAD_REQUEST);
        }

        if (companyRepository.findByUserId(user.getId()).isPresent()) {
            throw new ApiException("This user already has a company profile", HttpStatus.CONFLICT);
        }

        Company company = new Company();
        company.setUser(user);
        company.setCompanyName(request.getCompanyName().trim());
        company.setDescription(request.getDescription());
        company.setWebsite(request.getWebsite());
        company.setIndustry(request.getIndustry());
        company.setLocation(request.getLocation());

        Company saved = companyRepository.save(company);
        return new CompanyDTO(saved);
    }

    @Transactional
    public CompanyDTO update(Long id, CompanyUpdateRequest request) {
        Company company = findOrThrow(id);

        company.setCompanyName(request.getCompanyName().trim());
        company.setDescription(request.getDescription());
        company.setWebsite(request.getWebsite());
        company.setIndustry(request.getIndustry());
        company.setLocation(request.getLocation());

        Company saved = companyRepository.save(company);
        return new CompanyDTO(saved);
    }

    @Transactional
    public void delete(Long id) {
        Company company = findOrThrow(id);
        companyRepository.delete(company);
    }

    private Company findOrThrow(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ApiException("Company not found with id: " + id, HttpStatus.NOT_FOUND));
    }
}