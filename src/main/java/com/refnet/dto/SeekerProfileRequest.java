package com.refnet.dto;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class SeekerProfileRequest {

    private String linkedInUrl;

    @Email(message = "Invalid college email format")
    private String collegeEmail;

    private String skills;

    private String bio;
}
