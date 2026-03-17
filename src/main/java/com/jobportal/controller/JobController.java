package com.jobportal.controller;

import com.jobportal.dto.JobPostRequest;
import com.jobportal.dto.JobPostResponse;
import com.jobportal.dto.MessageResponse;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.model.JobStatus;
import com.jobportal.model.User;
import com.jobportal.repository.UserRepository;
import com.jobportal.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<Page<JobPostResponse>> getAllJobs(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) JobStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "postedDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<JobPostResponse> jobs = jobService.getAllJobs(title, location, status, pageable);
        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobPostResponse> getJobById(@PathVariable Long id) {
        JobPostResponse response = jobService.getJobById(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<JobPostResponse> createJob(@Valid @RequestBody JobPostRequest request) {
        Long employerId = getAuthenticatedUserId();
        JobPostResponse response = jobService.createJob(request, employerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobPostResponse> updateJob(
            @PathVariable Long id,
            @Valid @RequestBody JobPostRequest request) {
        Long employerId = getAuthenticatedUserId();
        JobPostResponse response = jobService.updateJob(id, request, employerId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteJob(@PathVariable Long id) {
        Long employerId = getAuthenticatedUserId();
        jobService.deleteJob(id, employerId);
        return ResponseEntity.ok(MessageResponse.builder()
                .message("Job post deleted successfully")
                .build());
    }

    private Long getAuthenticatedUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        return user.getId();
    }
}
