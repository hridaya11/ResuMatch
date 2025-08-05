package com.resumatch.service.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIService {

    @Value("${ai.api.key}")
    private String apiKey;

    @Value("${ai.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ScoringResult scoreResume(String resumeText, String jobDescriptionText) {
        try {
            log.info("Starting resume scoring with AI service");
            String prompt = buildScoringPrompt(resumeText, jobDescriptionText);
            String response = callGeminiAPI(prompt);
            return parseScoringResponse(response);
        } catch (Exception e) {
            log.error("Error scoring resume with AI: {}", e.getMessage(), e);
            // Return default response if AI fails
            return new ScoringResult(50, "Unable to generate detailed suggestions at this time. Error: " + e.getMessage());
        }
    }

    public String suggestRewrite(String sectionText, String jobDescriptionText) {
        try {
            log.info("Starting rewrite suggestion with AI service");
            String prompt = buildRewritePrompt(sectionText, jobDescriptionText);
            String response = callGeminiAPI(prompt);
            return parseRewriteResponse(response);
        } catch (Exception e) {
            log.error("Error getting rewrite suggestion from AI: {}", e.getMessage(), e);
            return "Unable to generate rewrite suggestion at this time. Error: " + e.getMessage();
        }
    }

    private String buildScoringPrompt(String resumeText, String jobDescriptionText) {
        return String.format("""
            You are an expert HR professional and resume reviewer. Please analyze the following resume against the job description and provide a detailed assessment.
            
            RESUME CONTENT:
            %s
            
            JOB DESCRIPTION:
            %s
            
            Please provide your response in the following JSON format only (no additional text):
            {
                "score": [number between 0-100],
                "suggestions": "[detailed suggestions for improvement including specific skills to add, experience to highlight, keywords to include, and areas for improvement]"
            }
            
            Focus your analysis on:
            1. Skills match and alignment
            2. Experience relevance and depth
            3. Keywords and terminology alignment
            4. Missing qualifications or requirements
            5. Specific areas for improvement
            6. Recommendations for better positioning
            
            Be specific and actionable in your suggestions.
            """, resumeText, jobDescriptionText);
    }

    private String buildRewritePrompt(String sectionText, String jobDescriptionText) {
        String contextualInfo = jobDescriptionText != null ?
                "Job Description Context:\n" + jobDescriptionText + "\n\n" : "";

        return String.format("""
            You are an expert resume writer. %sPlease rewrite the following resume section to be more impactful, achievement-oriented, and professional. 
            Make it more compelling while keeping it truthful and relevant to the job requirements if provided.
            
            ORIGINAL SECTION:
            %s
            
            Please provide only the improved rewritten text without any additional formatting, explanations, or quotation marks. 
            Focus on:
            - Using action verbs and quantifiable achievements
            - Making it more specific and results-oriented
            - Aligning with industry best practices
            - Improving readability and impact
            """, contextualInfo, sectionText);
    }

    private String callGeminiAPI(String prompt) {
        try {
            log.info("Calling Gemini API with URL: {}", apiUrl);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-goog-api-key", apiKey);

            // Gemini API request structure
            Map<String, Object> content = new HashMap<>();
            Map<String, Object> part = new HashMap<>();
            part.put("text", prompt);
            content.put("parts", List.of(part));

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("contents", List.of(content));

            // Generation config for better responses
            Map<String, Object> generationConfig = new HashMap<>();
            generationConfig.put("temperature", 0.7);
            generationConfig.put("topK", 40);
            generationConfig.put("topP", 0.95);
            generationConfig.put("maxOutputTokens", 1024);
            requestBody.put("generationConfig", generationConfig);

            log.info("Request body prepared, making API call");

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, request, String.class);

            log.info("Gemini API response status: {}", response.getStatusCode());
            log.debug("Gemini API response body: {}", response.getBody());

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return extractGeminiResponse(response.getBody());
            } else {
                throw new RuntimeException("Invalid response from Gemini API: " + response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("Error calling Gemini API: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to call Gemini API: " + e.getMessage(), e);
        }
    }

    private String extractGeminiResponse(String responseBody) {
        try {
            JsonNode rootNode = objectMapper.readTree(responseBody);
            JsonNode candidates = rootNode.get("candidates");

            if (candidates != null && candidates.isArray() && candidates.size() > 0) {
                JsonNode firstCandidate = candidates.get(0);
                JsonNode content = firstCandidate.get("content");

                if (content != null) {
                    JsonNode parts = content.get("parts");
                    if (parts != null && parts.isArray() && parts.size() > 0) {
                        JsonNode firstPart = parts.get(0);
                        JsonNode text = firstPart.get("text");
                        if (text != null) {
                            return text.asText();
                        }
                    }
                }
            }

            throw new RuntimeException("Unable to extract text from Gemini response");

        } catch (Exception e) {
            log.error("Error extracting Gemini response: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to parse Gemini response", e);
        }
    }

    private ScoringResult parseScoringResponse(String response) {
        try {
            log.info("Parsing scoring response: {}", response.substring(0, Math.min(200, response.length())));

            // Clean the response - remove any markdown formatting or extra text
            String cleanedResponse = response.trim();

            // Find JSON content if it's wrapped in other text
            int jsonStart = cleanedResponse.indexOf("{");
            int jsonEnd = cleanedResponse.lastIndexOf("}");

            if (jsonStart >= 0 && jsonEnd > jsonStart) {
                cleanedResponse = cleanedResponse.substring(jsonStart, jsonEnd + 1);
            }

            JsonNode jsonNode = objectMapper.readTree(cleanedResponse);

            int score = 50; // default
            String suggestions = "Unable to parse AI response properly.";

            if (jsonNode.has("score")) {
                score = jsonNode.get("score").asInt();
            }

            if (jsonNode.has("suggestions")) {
                suggestions = jsonNode.get("suggestions").asText();
            }

            // Validate score range
            score = Math.max(0, Math.min(100, score));

            log.info("Successfully parsed scoring response - Score: {}", score);
            return new ScoringResult(score, suggestions);

        } catch (Exception e) {
            log.error("Error parsing AI scoring response: {}", e.getMessage(), e);
            log.error("Raw response was: {}", response);

            // Try to extract meaningful information even if JSON parsing fails
            String suggestions = "AI analysis completed but response format was unexpected. Raw response: " +
                    response.substring(0, Math.min(500, response.length()));

            return new ScoringResult(50, suggestions);
        }
    }

    private String parseRewriteResponse(String response) {
        try {
            log.info("Parsing rewrite response");

            // Clean the response - remove any markdown formatting
            String cleanedResponse = response.trim();

            // Remove common markdown formatting
            cleanedResponse = cleanedResponse.replaceAll("```[a-zA-Z]*\\n?", "");
            cleanedResponse = cleanedResponse.replaceAll("\\*\\*", "");
            cleanedResponse = cleanedResponse.replaceAll("\\*", "");

            // Remove quotes if the entire response is wrapped in them
            if (cleanedResponse.startsWith("\"") && cleanedResponse.endsWith("\"")) {
                cleanedResponse = cleanedResponse.substring(1, cleanedResponse.length() - 1);
            }

            return cleanedResponse.trim();

        } catch (Exception e) {
            log.error("Error parsing AI rewrite response: {}", e.getMessage(), e);
            return "Unable to parse rewrite suggestion. Raw response: " + response;
        }
    }

    @Data
    public static class ScoringResult {
        private final int score;
        private final String suggestions;
    }
}