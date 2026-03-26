package com.jobportal.backend.controller;

import com.jobportal.backend.dto.MessageResponse;
import com.jobportal.backend.model.Application;
import com.jobportal.backend.model.Job;
import com.jobportal.backend.model.User;
import com.jobportal.backend.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    @Autowired
    private JobService jobService;

    // GET /api/jobs — get all active jobs (public)
    @GetMapping
    public ResponseEntity<List<Job>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    // GET /api/jobs/search?keyword=java — search jobs
    @GetMapping("/search")
    public ResponseEntity<List<Job>> searchJobs(@RequestParam String keyword) {
        return ResponseEntity.ok(jobService.searchJobs(keyword));
    }

    // GET /api/jobs/{id} — get single job
    @GetMapping("/{id}")
    public ResponseEntity<?> getJob(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(jobService.getJobById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(e.getMessage()));
        }
    }

    // POST /api/jobs — recruiter posts a job
    @PostMapping
    public ResponseEntity<?> createJob(@RequestBody Job job,
                                       @AuthenticationPrincipal User user) {
        try {
            Job created = jobService.createJob(job, user);
            return ResponseEntity.ok(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(e.getMessage()));
        }
    }

    // GET /api/jobs/my-jobs — recruiter sees their posted jobs
    @GetMapping("/my-jobs")
    public ResponseEntity<List<Job>> getMyJobs(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(jobService.getJobsByRecruiter(user));
    }

    // POST /api/jobs/{id}/apply — seeker applies to a job
    @PostMapping("/{id}/apply")
    public ResponseEntity<?> applyToJob(@PathVariable Long id,
                                        @RequestBody Map<String, String> body,
                                        @AuthenticationPrincipal User user) {
        try {
            String coverLetter = body.getOrDefault("coverLetter", "");
            Application application = jobService.applyToJob(id, user, coverLetter);
            return ResponseEntity.ok(application);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(e.getMessage()));
        }
    }

    // GET /api/jobs/my-applications — seeker sees their applications
    @GetMapping("/my-applications")
    public ResponseEntity<List<Application>> getMyApplications(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(jobService.getMyApplications(user));
    }

    // GET /api/jobs/{id}/applications — recruiter sees applicants for a job
    @GetMapping("/{id}/applications")
    public ResponseEntity<?> getApplicationsForJob(@PathVariable Long id,
                                                   @AuthenticationPrincipal User user) {
        try {
            return ResponseEntity.ok(jobService.getApplicationsForJob(id, user));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(e.getMessage()));
        }
    }

    // PUT /api/jobs/applications/{id}/status — recruiter updates status
    @PutMapping("/applications/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id,
                                          @RequestBody Map<String, String> body) {
        try {
            String status = body.get("status");
            Application updated = jobService.updateApplicationStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(e.getMessage()));
        }
    }

    // DELETE /api/jobs/{id} — recruiter deletes their job
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteJob(@PathVariable Long id,
                                       @AuthenticationPrincipal User user) {
        try {
            jobService.deleteJob(id, user);
            return ResponseEntity.ok(new MessageResponse("Job deleted successfully!"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(e.getMessage()));
        }
    }
}