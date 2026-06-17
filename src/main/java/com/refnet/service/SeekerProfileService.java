package com.refnet.service;

import com.refnet.dto.SeekerProfileRequest;
import com.refnet.dto.SeekerProfileResponse;
import com.refnet.exception.ResourceNotFoundException;
import com.refnet.model.SeekerProfile;
import com.refnet.model.User;
import com.refnet.repository.SeekerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SeekerProfileService {

    private final SeekerProfileRepository seekerProfileRepository;

    @Transactional
    public SeekerProfileResponse createOrUpdateProfile(User user, SeekerProfileRequest request) {
        SeekerProfile profile = seekerProfileRepository.findByUser(user)
                .orElse(SeekerProfile.builder().user(user).build());

        profile.setLinkedInUrl(request.getLinkedInUrl());
        if (request.getCollegeEmail() != null) {
            profile.setCollegeEmail(request.getCollegeEmail());
            profile.setCollegeEmailVerified(false);
        }
        profile.setSkills(request.getSkills());
        profile.setBio(request.getBio());

        SeekerProfile saved = seekerProfileRepository.save(profile);
        return toResponse(saved);
    }

    public SeekerProfileResponse getProfile(User user) {
        SeekerProfile profile = seekerProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Seeker profile not found"));
        return toResponse(profile);
    }

    @Transactional
    public void updateResumePath(User user, String resumePath) {
        SeekerProfile profile = seekerProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Seeker profile not found"));
        profile.setResumePath(resumePath);
        seekerProfileRepository.save(profile);
    }

    public SeekerProfile getProfileEntity(User user) {
        return seekerProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Seeker profile not found"));
    }

    private SeekerProfileResponse toResponse(SeekerProfile profile) {
        return SeekerProfileResponse.builder()
                .id(profile.getId())
                .userId(profile.getUser().getId())
                .linkedInUrl(profile.getLinkedInUrl())
                .collegeEmail(profile.getCollegeEmail())
                .collegeEmailVerified(profile.isCollegeEmailVerified())
                .resumePath(profile.getResumePath())
                .skills(profile.getSkills())
                .bio(profile.getBio())
                .build();
    }
}
