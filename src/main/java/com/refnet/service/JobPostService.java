package com.refnet.service;

import com.refnet.dto.JobPostRequest;
import com.refnet.dto.JobPostResponse;
import com.refnet.exception.BadRequestException;
import com.refnet.exception.ResourceNotFoundException;
import com.refnet.exception.UnauthorizedException;
import com.refnet.model.EmployeeProfile;
import com.refnet.model.JobPost;
import com.refnet.model.User;
import com.refnet.repository.EmployeeProfileRepository;
import com.refnet.repository.JobPostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobPostService {

    private final JobPostRepository jobPostRepository;
    private final EmployeeProfileRepository employeeProfileRepository;

    @Transactional
    public JobPostResponse createJobPost(User employee, JobPostRequest request) {
        EmployeeProfile profile = employeeProfileRepository.findByUser(employee)
                .orElseThrow(() -> new BadRequestException("Employee profile not found. Create profile first."));

        JobPost jobPost = JobPost.builder()
                .employee(employee)
                .company(profile.getCompany())
                .jobTitle(request.getJobTitle())
                .jobId(request.getJobId())
                .jobLink(request.getJobLink())
                .description(request.getDescription())
                .active(true)
                .build();

        return toResponse(jobPostRepository.save(jobPost));
    }

    public List<JobPostResponse> getActiveJobs() {
        return jobPostRepository.findByActiveTrue().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<JobPostResponse> getEmployeeJobs(User employee) {
        return jobPostRepository.findByEmployee(employee).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public JobPostResponse deactivateJob(User employee, Long jobPostId) {
        JobPost jobPost = jobPostRepository.findById(jobPostId)
                .orElseThrow(() -> new ResourceNotFoundException("Job post not found"));

        if (!jobPost.getEmployee().getId().equals(employee.getId())) {
            throw new UnauthorizedException("You can only deactivate your own job posts");
        }

        jobPost.setActive(false);
        return toResponse(jobPostRepository.save(jobPost));
    }

    public JobPost getActiveJobPost(Long jobPostId) {
        JobPost jobPost = jobPostRepository.findById(jobPostId)
                .orElseThrow(() -> new ResourceNotFoundException("Job post not found"));

        if (!jobPost.isActive()) {
            throw new BadRequestException("Job post is not active");
        }

        return jobPost;
    }

    private JobPostResponse toResponse(JobPost jobPost) {
        return JobPostResponse.builder()
                .id(jobPost.getId())
                .employeeId(jobPost.getEmployee().getId())
                .employeeName(jobPost.getEmployee().getName())
                .companyId(jobPost.getCompany().getId())
                .companyName(jobPost.getCompany().getName())
                .jobTitle(jobPost.getJobTitle())
                .jobId(jobPost.getJobId())
                .jobLink(jobPost.getJobLink())
                .description(jobPost.getDescription())
                .active(jobPost.isActive())
                .createdAt(jobPost.getCreatedAt())
                .build();
    }
}
