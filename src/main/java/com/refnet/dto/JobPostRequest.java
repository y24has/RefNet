package com.refnet.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class JobPostRequest {

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    private String jobId;

    private String jobLink;

    private String description;
}
