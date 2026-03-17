package com.jobportal.repository;

import com.jobportal.model.JobPost;
import com.jobportal.model.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobPostRepository extends JpaRepository<JobPost, Long> {

    List<JobPost> findByEmployerId(Long employerId);

    Page<JobPost> findByStatus(JobStatus status, Pageable pageable);

    @Query("SELECT j FROM JobPost j WHERE " +
            "(:title IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', CAST(:title AS string), '%'))) AND " +
            "(:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', CAST(:location AS string), '%'))) AND " +
            "(:status IS NULL OR j.status = :status)")
    Page<JobPost> searchJobs(@Param("title") String title,
                             @Param("location") String location,
                             @Param("status") JobStatus status,
                             Pageable pageable);

    boolean existsByIdAndEmployerId(Long id, Long employerId);
}