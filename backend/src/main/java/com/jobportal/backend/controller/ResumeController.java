package com.jobportal.backend.controller;

import com.jobportal.backend.dto.MessageResponse;
import com.jobportal.backend.model.Resume;
import com.jobportal.backend.model.User;
import com.jobportal.backend.service.AIService;
import com.jobportal.backend.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private AIService aiService;

    // POST /api/resume/upload — upload PDF resume
    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(@RequestParam("file") MultipartFile file,
                                          @AuthenticationPrincipal User user) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Please select a file!"));
            }
            if (!file.getOriginalFilename().endsWith(".pdf")) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Only PDF files are allowed!"));
            }
            Resume resume = resumeService.uploadAndParseResume(file, user);
            return ResponseEntity.ok(resume);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error uploading resume: " + e.getMessage()));
        }
    }

    // GET /api/resume/my — get my parsed resume
    @GetMapping("/my")
    public ResponseEntity<?> getMyResume(@AuthenticationPrincipal User user) {
        try {
            Resume resume = resumeService.getResumeByUser(user);
            return ResponseEntity.ok(resume);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(e.getMessage()));
        }
    }

    // POST /api/resume/cover-letter — generate cover letter
    @PostMapping("/cover-letter")
    public ResponseEntity<?> generateCoverLetter(@RequestBody Map<String, String> body,
                                                  @AuthenticationPrincipal User user) {
        try {
            String jobTitle = body.get("jobTitle");
            String jobDescription = body.get("jobDescription");

            // Get user's resume summary
            Resume resume = resumeService.getResumeByUser(user);
            String resumeSummary = resume.getSummary();

            String coverLetter = aiService.generateCoverLetter(
                    jobTitle, jobDescription, resumeSummary);

            return ResponseEntity.ok(Map.of("coverLetter", coverLetter));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    // POST /api/resume/recommend — get AI job recommendations
    @PostMapping("/recommend")
    public ResponseEntity<?> recommendJobs(@RequestBody Map<String, String> body,
                                            @AuthenticationPrincipal User user) {
        try {
            String availableJobs = body.get("jobs");
            Resume resume = resumeService.getResumeByUser(user);
            String recommendations = aiService.recommendJobs(
                    resume.getSummary(), availableJobs);
            return ResponseEntity.ok(Map.of("recommendations", recommendations));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }
}