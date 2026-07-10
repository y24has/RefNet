package com.refnet.controller;

import com.refnet.dto.*;
import com.refnet.model.User;
import com.refnet.service.JobPostService;
import com.refnet.service.ReferralRequestService;
import com.refnet.service.SeekerProfileService;
import com.refnet.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seeker")
@Tag(name = "Seeker")
public class SeekerController {

    private final SeekerProfileService seekerProfileService;
    private final FileStorageService fileStorageService;
    private final JobPostService jobPostService;
    private final ReferralRequestService referralRequestService;

    public SeekerController(SeekerProfileService seekerProfileService,
                            FileStorageService fileStorageService,
                            JobPostService jobPostService,
                            ReferralRequestService referralRequestService) {
        this.seekerProfileService = seekerProfileService;
        this.fileStorageService = fileStorageService;
        this.jobPostService = jobPostService;
        this.referralRequestService = referralRequestService;
    }

    @PostMapping("/profile")
    @Operation(summary = "Create or update seeker profile")
    public ResponseEntity<SeekerProfileResponse> createOrUpdateProfile(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody SeekerProfileRequest request) {
        return ResponseEntity.ok(seekerProfileService.createOrUpdateProfile(currentUser, request));
    }

    @GetMapping("/profile")
    @Operation(summary = "Get seeker profile")
    public ResponseEntity<SeekerProfileResponse> getProfile(
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(seekerProfileService.getProfile(currentUser));
    }

    @PostMapping(value = "/upload-resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload resume file")
    public ResponseEntity<Map<String, String>> uploadResume(
            @AuthenticationPrincipal User currentUser,
            @RequestParam("file") MultipartFile file) {
        String filename = fileStorageService.storeResume(currentUser, file);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("filename", filename, "message", "Resume uploaded successfully"));
    }

    @GetMapping("/jobs")
    @Operation(summary = "Get all active job posts")
    public ResponseEntity<List<JobPostResponse>> getActiveJobs() {
        return ResponseEntity.ok(jobPostService.getActiveJobs());
    }

    @PostMapping("/request/{jobPostId}")
    @Operation(summary = "Create a referral request for a job post")
    public ResponseEntity<ReferralRequestResponse> createReferralRequest(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long jobPostId,
            @RequestBody(required = false) ReferralRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(referralRequestService.createRequest(currentUser, jobPostId, request));
    }

    @GetMapping("/requests")
    @Operation(summary = "Get seeker's referral requests")
    public ResponseEntity<List<ReferralRequestResponse>> getRequests(
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(referralRequestService.getSeekerRequests(currentUser));
    }
}
