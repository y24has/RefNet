package com.refnet.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EmployeeProfileRequest {

    @NotBlank(message = "Work email is required")
    @Email(message = "Invalid work email format")
    private String workEmail;

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Company domain is required")
    private String companyDomain;
}
