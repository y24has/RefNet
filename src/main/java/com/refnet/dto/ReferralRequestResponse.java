package com.refnet.dto;

import com.refnet.model.ReferralStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReferralRequestResponse {

    private Long id;
    private Long seekerId;
    private String seekerName;
    private Long jobPostId;
    private String jobTitle;
    private Long employeeId;
    private String employeeName;
    private String message;
    private ReferralStatus status;
    private LocalDateTime createdAt;
}
