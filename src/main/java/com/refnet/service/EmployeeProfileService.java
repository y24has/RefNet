package com.refnet.service;

import com.refnet.dto.EmployeeProfileRequest;
import com.refnet.dto.EmployeeProfileResponse;
import com.refnet.exception.ResourceNotFoundException;
import com.refnet.model.Company;
import com.refnet.model.EmployeeProfile;
import com.refnet.model.User;
import com.refnet.repository.CompanyRepository;
import com.refnet.repository.EmployeeProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmployeeProfileService {

    private final EmployeeProfileRepository employeeProfileRepository;
    private final CompanyRepository companyRepository;

    @Transactional
    public EmployeeProfileResponse createOrUpdateProfile(User user, EmployeeProfileRequest request) {
        Company company = companyRepository.findByDomain(request.getCompanyDomain())
                .orElseGet(() -> companyRepository.save(Company.builder()
                        .name(request.getCompanyName())
                        .domain(request.getCompanyDomain())
                        .build()));

        EmployeeProfile profile = employeeProfileRepository.findByUser(user)
                .orElse(EmployeeProfile.builder().user(user).build());

        profile.setWorkEmail(request.getWorkEmail());
        profile.setWorkEmailVerified(false);
        profile.setCompany(company);

        EmployeeProfile saved = employeeProfileRepository.save(profile);
        return toResponse(saved);
    }

    public EmployeeProfileResponse getProfile(User user) {
        EmployeeProfile profile = employeeProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"));
        return toResponse(profile);
    }

    private EmployeeProfileResponse toResponse(EmployeeProfile profile) {
        return EmployeeProfileResponse.builder()
                .id(profile.getId())
                .userId(profile.getUser().getId())
                .workEmail(profile.getWorkEmail())
                .workEmailVerified(profile.isWorkEmailVerified())
                .companyId(profile.getCompany().getId())
                .companyName(profile.getCompany().getName())
                .companyDomain(profile.getCompany().getDomain())
                .build();
    }
}
