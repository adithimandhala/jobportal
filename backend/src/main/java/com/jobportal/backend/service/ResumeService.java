package com.jobportal.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobportal.backend.model.Resume;
import com.jobportal.backend.model.User;
import com.jobportal.backend.repository.ResumeRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class ResumeService {

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private AIService aiService;

    @Value("${file.upload.dir}")
    private String uploadDir;

    // Upload PDF and parse with AI
    public Resume uploadAndParseResume(MultipartFile file, User user) throws IOException {

        // Create upload directory if not exists
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Save file to disk
        String fileName = user.getId() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath,
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        // Extract text from PDF using PDFBox
        String extractedText = extractTextFromPDF(filePath.toFile());

        // Send to Gemini for parsing
        String parsedJson = aiService.parseResume(extractedText);

        // Save or update resume
        Resume resume = resumeRepository.findByUser(user)
                .orElse(new Resume());

        resume.setUser(user);
        resume.setFileName(file.getOriginalFilename());
        resume.setFilePath(filePath.toString());
        resume.setExtractedText(extractedText);

        // Parse AI response
        try {
            String cleanJson = parsedJson
                    .replaceAll("```json", "")
                    .replaceAll("```", "")
                    .trim();
            ObjectMapper mapper = new ObjectMapper();
            JsonNode node = mapper.readTree(cleanJson);
            resume.setParsedSkills(node.path("skills").asText());
            resume.setParsedExperience(node.path("experience").asText());
            resume.setParsedEducation(node.path("education").asText());
            resume.setSummary(node.path("summary").asText());
        } catch (Exception e) {
            resume.setSummary(parsedJson);
        }

        return resumeRepository.save(resume);
    }

    // Extract text from PDF using PDFBox 3.x
    private String extractTextFromPDF(File file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    // Get resume by user
    public Resume getResumeByUser(User user) {
        return resumeRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("No resume found!"));
    }
}