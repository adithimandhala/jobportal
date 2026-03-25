package com.jobportal.backend.repository;

import com.jobportal.backend.model.Application;
import com.jobportal.backend.model.Job;
import com.jobportal.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    // Get all applications by a job seeker
    List<Application> findByUser(User user);

    // Get all applications for a job (recruiter view)
    List<Application> findByJob(Job job);

    // Check if user already applied to a job
    boolean existsByUserAndJob(User user, Job job);

    // Get specific application
    Optional<Application> findByUserAndJob(User user, Job job);

    // Count applications for a job
    long countByJob(Job job);
}