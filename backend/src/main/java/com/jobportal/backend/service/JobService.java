package com.jobportal.backend.service;

import com.jobportal.backend.model.Application;
import com.jobportal.backend.model.Job;
import com.jobportal.backend.model.User;
import com.jobportal.backend.repository.ApplicationRepository;
import com.jobportal.backend.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    // Recruiter posts a new job
    public Job createJob(Job job, User recruiter) {
        job.setPostedBy(recruiter);
        job.setActive(true);
        return jobRepository.save(job);
    }

    // Get all active jobs
    public List<Job> getAllJobs() {
        return jobRepository.findByActiveTrue();
    }

    // Get single job by id
    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found!"));
    }

    // Search jobs by keyword
    public List<Job> searchJobs(String keyword) {
        return jobRepository.searchJobs(keyword);
    }

    // Get jobs posted by recruiter
    public List<Job> getJobsByRecruiter(User recruiter) {
        return jobRepository.findByPostedBy(recruiter);
    }

    // Seeker applies to a job
    public Application applyToJob(Long jobId, User user, String coverLetter) {
        Job job = getJobById(jobId);

        // Check if already applied
        if (applicationRepository.existsByUserAndJob(user, job)) {
            throw new RuntimeException("You have already applied to this job!");
        }

        Application application = new Application();
        application.setJob(job);
        application.setUser(user);
        application.setCoverLetter(coverLetter);

        return applicationRepository.save(application);
    }

    // Get all applications for a seeker
    public List<Application> getMyApplications(User user) {
        return applicationRepository.findByUser(user);
    }

    // Get all applications for a job (recruiter view)
    public List<Application> getApplicationsForJob(Long jobId, User recruiter) {
        Job job = getJobById(jobId);
        return applicationRepository.findByJob(job);
    }

    // Update application status (recruiter)
    public Application updateApplicationStatus(Long applicationId, String status) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found!"));
        application.setStatus(status);
        return applicationRepository.save(application);
    }

    // Delete job (recruiter)
    public void deleteJob(Long jobId, User recruiter) {
        Job job = getJobById(jobId);
        if (!job.getPostedBy().getId().equals(recruiter.getId())) {
            throw new RuntimeException("You can only delete your own jobs!");
        }
        job.setActive(false);
        jobRepository.save(job);
    }
}