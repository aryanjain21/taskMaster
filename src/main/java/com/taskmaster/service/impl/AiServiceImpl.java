package com.taskmaster.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmaster.dto.response.AiGenerateResponse;
import com.taskmaster.exception.BadRequestException;
import com.taskmaster.service.AiService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
public class AiServiceImpl implements AiService {

    private final WebClient webClient;
    private final String model;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AiServiceImpl(@Value("${app.openai.api-key}") String apiKey,
                          @Value("${app.openai.model}") String model,
                          @Value("${app.openai.api-url}") String apiUrl) {
        this.model = model;
        this.webClient = WebClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Override
    public AiGenerateResponse generateTaskDescription(String input) {
        String systemPrompt = """
                You are a task management assistant. Given a brief user input about a task, \
                generate a clear, concise task title and a detailed description. \
                Respond ONLY in the following JSON format:
                {"title": "...", "description": "..."}
                Do not include any other text.""";

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", input)
                ),
                "temperature", 0.7,
                "max_tokens", 500
        );

        try {
            String responseBody = webClient.post()
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(responseBody);
            String content = root.path("choices").get(0).path("message").path("content").asText();

            JsonNode parsed = objectMapper.readTree(content);
            return AiGenerateResponse.builder()
                    .generatedTitle(parsed.path("title").asText())
                    .generatedDescription(parsed.path("description").asText())
                    .build();

        } catch (Exception e) {
            throw new BadRequestException(
                    "AI generation failed. Please ensure OPENAI_API_KEY is configured. Error: "
                            + e.getMessage());
        }
    }
}
