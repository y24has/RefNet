package com.refnet.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobPostResponse {

    private Long id;
    private Long employeeId;
    private String employeeName;
    private Long companyId;
    private String companyName;
    private String jobTitle;
    private String jobId;
    private String jobLink;
    private String description;
    private boolean active;
    private LocalDateTime createdAt;
}
