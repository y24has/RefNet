package com.refnet.controller;

import com.refnet.dto.*;
import com.refnet.model.ReferralStatus;
import com.refnet.model.User;
import com.refnet.service.EmployeeProfileService;
import com.refnet.service.JobPostService;
import com.refnet.service.ReferralRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employee")
@RequiredArgsConstructor
@Tag(name = "Employee")
public class EmployeeController {

    private final EmployeeProfileService employeeProfileService;
    private final JobPostService jobPostService;
    private final ReferralRequestService referralRequestService;

    @PostMapping("/profile")
    @Operation(summary = "Create or update employee profile")
    public ResponseEntity<EmployeeProfileResponse> createOrUpdateProfile(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody EmployeeProfileRequest request) {
        return ResponseEntity.ok(employeeProfileService.createOrUpdateProfile(currentUser, request));
    }

    @GetMapping("/profile")
    @Operation(summary = "Get employee profile")
    public ResponseEntity<EmployeeProfileResponse> getProfile(
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(employeeProfileService.getProfile(currentUser));
    }

    @PostMapping("/jobs")
    @Operation(summary = "Create a new job post")
    public ResponseEntity<JobPostResponse> createJobPost(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody JobPostRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jobPostService.createJobPost(currentUser, request));
    }

    @GetMapping("/jobs")
    @Operation(summary = "Get employee's job posts")
    public ResponseEntity<List<JobPostResponse>> getJobs(
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(jobPostService.getEmployeeJobs(currentUser));
    }

    @DeleteMapping("/jobs/{id}")
    @Operation(summary = "Deactivate a job post")
    public ResponseEntity<JobPostResponse> deactivateJob(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id) {
        return ResponseEntity.ok(jobPostService.deactivateJob(currentUser, id));
    }

    @GetMapping("/requests")
    @Operation(summary = "Get incoming referral requests")
    public ResponseEntity<List<ReferralRequestResponse>> getRequests(
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(referralRequestService.getEmployeeRequests(currentUser));
    }

    @PatchMapping("/requests/{id}")
    @Operation(summary = "Accept or reject a referral request")
    public ResponseEntity<ReferralRequestResponse> updateRequestStatus(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id,
            @RequestParam ReferralStatus status) {
        return ResponseEntity.ok(referralRequestService.updateRequestStatus(currentUser, id, status));
    }
}
