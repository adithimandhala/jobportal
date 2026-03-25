package com.jobportal.backend.repository;

import com.jobportal.backend.model.Job;
import com.jobportal.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    // Get all active jobs
    List<Job> findByActiveTrue();

    // Search jobs by title or description
    @Query("SELECT j FROM Job j WHERE j.active = true AND " +
           "(LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.skills) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Job> searchJobs(@Param("keyword") String keyword);

    // Get jobs by location
    List<Job> findByLocationContainingIgnoreCaseAndActiveTrue(String location);

    // Get jobs posted by a specific recruiter
    List<Job> findByPostedBy(User postedBy);

    // Get jobs by type (FULL_TIME, INTERNSHIP etc)
    List<Job> findByJobTypeAndActiveTrue(String jobType);

    // Get jobs by experience level
    List<Job> findByExperienceLevelAndActiveTrue(String experienceLevel);
}