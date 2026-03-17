package com.jobportal.dto;

import com.jobportal.model.JobStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPostResponse {

    private Long id;
    private String title;
    private String description;
    private String location;
    private String salaryRange;
    private JobStatus status;
    private LocalDateTime postedDate;
    private Long employerId;
    private String employerUsername;
}
