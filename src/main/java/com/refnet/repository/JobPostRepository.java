package com.refnet.repository;

import com.refnet.model.JobPost;
import com.refnet.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobPostRepository extends JpaRepository<JobPost, Long> {

    List<JobPost> findByActiveTrue();

    List<JobPost> findByEmployeeAndActiveTrue(User employee);

    List<JobPost> findByEmployee(User employee);
}
