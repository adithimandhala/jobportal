package com.jobportal.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobportal.backend.model.ChatMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AIService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public AIService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = new ObjectMapper();
    }

    // ── Core method — sends prompt to Gemini and returns response ──
    private String callGemini(String prompt) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            List<Map<String, Object>> contents = new ArrayList<>();
            Map<String, Object> content = new HashMap<>();
            List<Map<String, Object>> parts = new ArrayList<>();
            Map<String, Object> part = new HashMap<>();

            part.put("text", prompt);
            parts.add(part);
            content.put("parts", parts);
            contents.add(content);
            requestBody.put("contents", contents);

            String response = webClient.post()
                    .uri(apiUrl + "?key=" + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            return root.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

        } catch (Exception e) {
            return "AI service error: " + e.getMessage();
        }
    }

    // ── Feature 1 — Parse resume PDF text ──
    public String parseResume(String resumeText) {
        String prompt = """
                You are a resume parser. Extract information from the following resume text and return ONLY a JSON object with these fields:
                {
                  "skills": "comma separated list of technical skills",
                  "experience": "summary of work experience",
                  "education": "education details",
                  "summary": "2-3 sentence professional summary"
                }
                
                Resume text:
                """ + resumeText;

        return callGemini(prompt);
    }

    // ── Feature 2 — Generate cover letter ──
    public String generateCoverLetter(String jobTitle, String jobDescription,
                                       String resumeSummary) {
        String prompt = """
                Write a professional cover letter for the following job.
                Keep it concise — 3 paragraphs maximum.
                Do not include date, address, or placeholder text.
                Start directly with "Dear Hiring Manager,"
                
                Job Title: """ + jobTitle + """
                
                Job Description: """ + jobDescription + """
                
                Candidate's Resume Summary: """ + resumeSummary;

        return callGemini(prompt);
    }

    // ── Feature 3 — Job recommendations ──
    public String recommendJobs(String resumeSummary, String availableJobs) {
        String prompt = """
                You are a job recommendation AI.
                Given the candidate's resume summary and a list of available jobs,
                rank the top 3 most suitable jobs and explain why each is a good fit.
                Return the result as a numbered list.
                
                Candidate Resume Summary:
                """ + resumeSummary + """
                
                Available Jobs:
                """ + availableJobs;

        return callGemini(prompt);
    }

    // ── Feature 4 — Career chatbot ──
    public String chat(List<ChatMessage> history, String newMessage) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("""
                You are a helpful career assistant for a job portal.
                You help job seekers with career advice, resume tips, interview preparation,
                and job search strategies. Be concise and practical.
                
                Conversation history:
                """);

        // Add last 10 messages for context
        int start = Math.max(0, history.size() - 10);
        for (int i = start; i < history.size(); i++) {
            ChatMessage msg = history.get(i);
            prompt.append(msg.getRole().equals("user") ? "User: " : "Assistant: ");
            prompt.append(msg.getMessage()).append("\n");
        }

        prompt.append("User: ").append(newMessage).append("\nAssistant:");

        return callGemini(prompt.toString());
    }
}