package com.refnet.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeekerProfileResponse {

    private Long id;
    private Long userId;
    private String linkedInUrl;
    private String collegeEmail;
    private boolean collegeEmailVerified;
    private String resumePath;
    private String skills;
    private String bio;
}
