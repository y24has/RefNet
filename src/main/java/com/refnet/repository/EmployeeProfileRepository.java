package com.refnet.repository;

import com.refnet.model.EmployeeProfile;
import com.refnet.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeProfileRepository extends JpaRepository<EmployeeProfile, Long> {

    Optional<EmployeeProfile> findByUser(User user);

    Optional<EmployeeProfile> findByUserId(Long userId);
}
