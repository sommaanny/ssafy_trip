package com.hyetakroute.backend.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
class GeminiClient {

    private final String apiKey;
    private final String endpoint;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    GeminiClient(
            @Value("${app.gms.api-key:}") String apiKey,
            @Value("${app.gms.endpoint}") String endpoint,
            RestClient.Builder restClientBuilder,
            ObjectMapper objectMapper
    ) {
        this.apiKey = apiKey;
        this.endpoint = endpoint;
        this.restClient = restClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    GeminiResponse generate(String prompt) {
        if (!StringUtils.hasText(apiKey)) {
            throw new IllegalStateException("GMS_KEY 또는 gms_key 환경변수가 설정되어 있지 않습니다.");
        }

        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of(
                        "parts", List.of(Map.of("text", prompt))
                )),
                "generationConfig", Map.of(
                        "temperature", 0.1,
                        "responseMimeType", "application/json"
                )
        );

        String response = restClient.post()
                .uri(endpoint)
                .contentType(MediaType.APPLICATION_JSON)
                .header("x-goog-api-key", apiKey)
                .body(body)
                .retrieve()
                .body(String.class);

        return parseResponse(response);
    }

    private GeminiResponse parseResponse(String response) {
        try {
            JsonNode root = objectMapper.readTree(response);
            String text = root.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text")
                    .asText("");
            int requestTokens = root.path("usageMetadata").path("promptTokenCount").asInt(0);
            int responseTokens = root.path("usageMetadata").path("candidatesTokenCount").asInt(0);
            if (!StringUtils.hasText(text)) {
                throw new IllegalStateException("Gemini 응답에 텍스트가 없습니다.");
            }
            return new GeminiResponse(text, requestTokens, responseTokens);
        } catch (RuntimeException | java.io.IOException e) {
            throw new IllegalStateException("Gemini 응답 파싱에 실패했습니다.", e);
        }
    }
}
