package com.refnet.repository;

import com.refnet.model.ReferralRequest;
import com.refnet.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReferralRequestRepository extends JpaRepository<ReferralRequest, Long> {

    List<ReferralRequest> findBySeeker(User seeker);

    List<ReferralRequest> findByEmployee(User employee);
}
