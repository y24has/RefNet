package com.refnet.service;

import com.refnet.dto.MessageResponse;
import com.refnet.exception.BadRequestException;
import com.refnet.exception.ResourceNotFoundException;
import com.refnet.model.*;
import com.refnet.repository.EmployeeProfileRepository;
import com.refnet.repository.OtpTokenRepository;
import com.refnet.repository.SeekerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpTokenRepository otpTokenRepository;
    private final SeekerProfileRepository seekerProfileRepository;
    private final EmployeeProfileRepository employeeProfileRepository;
    private final EmailService emailService;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Transactional
    public MessageResponse sendCollegeEmailOtp(User user, String email) {
        if (user.getRole() != Role.SEEKER) {
            throw new BadRequestException("Only seekers can verify college email");
        }

        SeekerProfile profile = seekerProfileRepository.findByUser(user)
                .orElseThrow(() -> new BadRequestException("Seeker profile not found. Create profile first."));

        profile.setCollegeEmail(email);
        seekerProfileRepository.save(profile);

        String otp = generateOtp();
        saveOtpToken(user, email, otp, OtpType.COLLEGE_EMAIL);
        emailService.sendOtpEmail(email, otp, "College Email");

        return MessageResponse.builder()
                .message("OTP sent to college email")
                .build();
    }

    @Transactional
    public MessageResponse verifyCollegeEmailOtp(User user, String email, String otp) {
        if (user.getRole() != Role.SEEKER) {
            throw new BadRequestException("Only seekers can verify college email");
        }

        OtpToken token = findValidOtp(user, email, otp, OtpType.COLLEGE_EMAIL);
        token.setUsed(true);
        otpTokenRepository.save(token);

        SeekerProfile profile = seekerProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Seeker profile not found"));

        profile.setCollegeEmail(email);
        profile.setCollegeEmailVerified(true);
        seekerProfileRepository.save(profile);

        return MessageResponse.builder()
                .message("College email verified successfully")
                .build();
    }

    @Transactional
    public MessageResponse sendWorkEmailOtp(User user, String email) {
        if (user.getRole() != Role.EMPLOYEE) {
            throw new BadRequestException("Only employees can verify work email");
        }

        EmployeeProfile profile = employeeProfileRepository.findByUser(user)
                .orElseThrow(() -> new BadRequestException("Employee profile not found. Create profile first."));

        profile.setWorkEmail(email);
        employeeProfileRepository.save(profile);

        String otp = generateOtp();
        saveOtpToken(user, email, otp, OtpType.WORK_EMAIL);
        emailService.sendOtpEmail(email, otp, "Work Email");

        return MessageResponse.builder()
                .message("OTP sent to work email")
                .build();
    }

    @Transactional
    public MessageResponse verifyWorkEmailOtp(User user, String email, String otp) {
        if (user.getRole() != Role.EMPLOYEE) {
            throw new BadRequestException("Only employees can verify work email");
        }

        OtpToken token = findValidOtp(user, email, otp, OtpType.WORK_EMAIL);
        token.setUsed(true);
        otpTokenRepository.save(token);

        EmployeeProfile profile = employeeProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"));

        profile.setWorkEmail(email);
        profile.setWorkEmailVerified(true);
        employeeProfileRepository.save(profile);

        return MessageResponse.builder()
                .message("Work email verified successfully")
                .build();
    }

    private OtpToken findValidOtp(User user, String email, String otp, OtpType type) {
        OtpToken token = otpTokenRepository
                .findTopByUserAndEmailAndTypeAndUsedFalseOrderByExpiresAtDesc(user, email, type)
                .orElseThrow(() -> new BadRequestException("No OTP found for this email"));

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("OTP has expired");
        }

        if (!token.getOtp().equals(otp)) {
            throw new BadRequestException("Invalid OTP");
        }

        return token;
    }

    private void saveOtpToken(User user, String email, String otp, OtpType type) {
        OtpToken token = OtpToken.builder()
                .user(user)
                .email(email)
                .otp(otp)
                .type(type)
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .used(false)
                .build();
        otpTokenRepository.save(token);
    }

    private String generateOtp() {
        int value = 100000 + RANDOM.nextInt(900000);
        return String.valueOf(value);
    }
}
