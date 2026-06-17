package com.refnet.service;

import com.refnet.dto.ReferralRequestDto;
import com.refnet.dto.ReferralRequestResponse;
import com.refnet.exception.BadRequestException;
import com.refnet.exception.ResourceNotFoundException;
import com.refnet.exception.UnauthorizedException;
import com.refnet.model.*;
import com.refnet.repository.ReferralRepository;
import com.refnet.repository.ReferralRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReferralRequestService {

    private final ReferralRequestRepository referralRequestRepository;
    private final ReferralRepository referralRepository;
    private final JobPostService jobPostService;

    @Transactional
    public ReferralRequestResponse createRequest(User seeker, Long jobPostId, ReferralRequestDto dto) {
        JobPost jobPost = jobPostService.getActiveJobPost(jobPostId);

        ReferralRequest request = ReferralRequest.builder()
                .seeker(seeker)
                .jobPost(jobPost)
                .employee(jobPost.getEmployee())
                .message(dto != null ? dto.getMessage() : null)
                .status(ReferralStatus.PENDING)
                .build();

        return toResponse(referralRequestRepository.save(request));
    }

    public List<ReferralRequestResponse> getSeekerRequests(User seeker) {
        return referralRequestRepository.findBySeeker(seeker).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ReferralRequestResponse> getEmployeeRequests(User employee) {
        return referralRequestRepository.findByEmployee(employee).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ReferralRequestResponse updateRequestStatus(User employee, Long requestId, ReferralStatus status) {
        if (status != ReferralStatus.ACCEPTED && status != ReferralStatus.REJECTED) {
            throw new BadRequestException("Status must be ACCEPTED or REJECTED");
        }

        ReferralRequest request = referralRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Referral request not found"));

        if (!request.getEmployee().getId().equals(employee.getId())) {
            throw new UnauthorizedException("You can only update your own incoming requests");
        }

        if (request.getStatus() != ReferralStatus.PENDING) {
            throw new BadRequestException("Request has already been processed");
        }

        request.setStatus(status);
        ReferralRequest saved = referralRequestRepository.save(request);

        if (status == ReferralStatus.ACCEPTED) {
            Referral referral = Referral.builder()
                    .referralRequest(saved)
                    .build();
            referralRepository.save(referral);
        }

        return toResponse(saved);
    }

    private ReferralRequestResponse toResponse(ReferralRequest request) {
        return ReferralRequestResponse.builder()
                .id(request.getId())
                .seekerId(request.getSeeker().getId())
                .seekerName(request.getSeeker().getName())
                .jobPostId(request.getJobPost().getId())
                .jobTitle(request.getJobPost().getJobTitle())
                .employeeId(request.getEmployee().getId())
                .employeeName(request.getEmployee().getName())
                .message(request.getMessage())
                .status(request.getStatus())
                .createdAt(request.getCreatedAt())
                .build();
    }
}
