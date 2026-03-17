package com.jobportal.service;

import com.jobportal.dto.JobPostRequest;
import com.jobportal.dto.JobPostResponse;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.model.JobPost;
import com.jobportal.model.JobStatus;
import com.jobportal.model.User;
import com.jobportal.repository.JobPostRepository;
import com.jobportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobService {

    private final JobPostRepository jobPostRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<JobPostResponse> getAllJobs(String title, String location, JobStatus status, Pageable pageable) {
        return jobPostRepository.searchJobs(title, location, status, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public JobPostResponse getJobById(Long id) {
        JobPost job = jobPostRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("JobPost", "id", id));
        return toResponse(job);
    }

    @Transactional
    public JobPostResponse createJob(JobPostRequest request, Long employerId) {
        User employer = userRepository.findById(employerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", employerId));
        if (employer.getRole().name().equals("SEEKER")) {
            throw new BadRequestException("Only EMPLOYER accounts can post jobs");
        }
        JobPost job = JobPost.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .location(request.getLocation())
                .salaryRange(request.getSalaryRange())
                .status(request.getStatus() != null ? request.getStatus() : JobStatus.OPEN)
                .employer(employer)
                .build();
        JobPost saved = jobPostRepository.save(job);
        log.info("Job created: id={}, title={}, employerId={}", saved.getId(), saved.getTitle(), employerId);
        return toResponse(saved);
    }

    @Transactional
    public JobPostResponse updateJob(Long jobId, JobPostRequest request, Long employerId) {
        JobPost job = jobPostRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("JobPost", "id", jobId));
        if (!job.getEmployer().getId().equals(employerId)) {
            throw new AccessDeniedException("You are not authorized to update this job posting");
        }
        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            job.setTitle(request.getTitle());
        }
        if (request.getDescription() != null && !request.getDescription().isBlank()) {
            job.setDescription(request.getDescription());
        }
        if (request.getLocation() != null) {
            job.setLocation(request.getLocation());
        }
        if (request.getSalaryRange() != null) {
            job.setSalaryRange(request.getSalaryRange());
        }
        if (request.getStatus() != null) {
            job.setStatus(request.getStatus());
        }
        JobPost updated = jobPostRepository.save(job);
        log.info("Job updated: id={}, employerId={}", updated.getId(), employerId);
        return toResponse(updated);
    }

    @Transactional
    public void deleteJob(Long jobId, Long employerId) {
        JobPost job = jobPostRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("JobPost", "id", jobId));
        if (!job.getEmployer().getId().equals(employerId)) {
            throw new AccessDeniedException("You are not authorized to delete this job posting");
        }
        jobPostRepository.delete(job);
        log.info("Job deleted: id={}, employerId={}", jobId, employerId);
    }

    private JobPostResponse toResponse(JobPost job) {
        return JobPostResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .location(job.getLocation())
                .salaryRange(job.getSalaryRange())
                .status(job.getStatus())
                .postedDate(job.getPostedDate())
                .employerId(job.getEmployer().getId())
                .employerUsername(job.getEmployer().getUsername())
                .build();
    }
}
