package com.refnet.repository;

import com.refnet.model.OtpToken;
import com.refnet.model.OtpType;
import com.refnet.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {

    Optional<OtpToken> findTopByUserAndEmailAndTypeAndUsedFalseOrderByExpiresAtDesc(
            User user, String email, OtpType type);
}
