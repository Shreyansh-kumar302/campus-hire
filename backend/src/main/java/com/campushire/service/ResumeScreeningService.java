package com.campushire.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ResumeScreeningService {

    public record ScreeningResult(int fitScore, String summary) {}

    private final String openAiApiKey;
    private final String openAiModel;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public ResumeScreeningService(
        @Value("${app.openai.api-key:}") String openAiApiKey,
        @Value("${app.openai.model:gpt-4o-mini}") String openAiModel,
        ObjectMapper objectMapper
    ) {
        this.openAiApiKey = openAiApiKey;
        this.openAiModel = openAiModel;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.create("https://api.openai.com/v1");
    }

    public ScreeningResult screenCandidate(String requiredSkills, String candidateSkills, String roleTitle) {
        if (openAiApiKey != null && !openAiApiKey.isBlank()) {
            try {
                return callOpenAi(requiredSkills, candidateSkills, roleTitle);
            } catch (Exception ignored) {
                // Fall back to deterministic keyword scoring if external API fails
            }
        }
        return deterministicScore(requiredSkills, candidateSkills, roleTitle);
    }

    private ScreeningResult callOpenAi(String requiredSkills, String candidateSkills, String roleTitle) throws Exception {
        String prompt = """
            Evaluate candidate fit for role "%s".
            Required skills: %s
            Candidate skills & pitch: %s
            Return strict JSON with integer "fitScore" (0-100) and concise string "summary" (max 2 sentences).
            """.formatted(roleTitle, requiredSkills, candidateSkills);

        Map<String, Object> body = Map.of(
            "model", openAiModel,
            "response_format", Map.of("type", "json_object"),
            "messages", List.of(
                Map.of("role", "system", "content", "You are a technical recruiter returning structured JSON."),
                Map.of("role", "user", "content", prompt)
            )
        );

        String raw = restClient.post()
            .uri("/chat/completions")
            .header("Authorization", "Bearer " + openAiApiKey)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .retrieve()
            .body(String.class);

        JsonNode root = objectMapper.readTree(raw);
        String content = root.path("choices").path(0).path("message").path("content").asText();
        JsonNode parsed = objectMapper.readTree(content);
        int score = Math.max(0, Math.min(100, parsed.path("fitScore").asInt(70)));
        String summary = parsed.path("summary").asText("Evaluated via LLM screening.");
        return new ScreeningResult(score, summary);
    }

    private ScreeningResult deterministicScore(String requiredSkills, String candidateSkills, String roleTitle) {
        Set<String> required = tokenize(requiredSkills);
        Set<String> candidate = tokenize(candidateSkills);

        List<String> matched = required.stream()
            .filter(candidate::contains)
            .sorted()
            .collect(Collectors.toList());

        List<String> missing = required.stream()
            .filter(r -> !candidate.contains(r))
            .sorted()
            .collect(Collectors.toList());

        int score = required.isEmpty()
            ? 75
            : (int) Math.round(35.0 + (65.0 * matched.size() / required.size()));
        score = Math.max(25, Math.min(98, score));

        String matchedText = matched.isEmpty() ? "none directly matched" : String.join(", ", matched);
        String missingText = missing.isEmpty() ? "none" : String.join(", ", missing);
        String summary = String.format(
            "Role: %s | Matched skills: %s | Gaps to probe: %s.",
            roleTitle, matchedText, missingText
        );
        return new ScreeningResult(score, summary);
    }

    private Set<String> tokenize(String text) {
        if (text == null || text.isBlank()) return Set.of();
        return Arrays.stream(text.toLowerCase().split("[,;/|\\s]+"))
            .map(String::trim)
            .filter(s -> s.length() >= 2)
            .collect(Collectors.toSet());
    }
}
