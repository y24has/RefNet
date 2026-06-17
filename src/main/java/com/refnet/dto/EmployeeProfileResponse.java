package com.refnet.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeProfileResponse {

    private Long id;
    private Long userId;
    private String workEmail;
    private boolean workEmailVerified;
    private Long companyId;
    private String companyName;
    private String companyDomain;
}
