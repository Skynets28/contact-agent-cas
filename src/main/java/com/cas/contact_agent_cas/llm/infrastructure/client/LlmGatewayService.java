package com.cas.contact_agent_cas.llm.infrastructure.client;

import com.cas.contact_agent_cas.config.LlmProperties;
import com.cas.contact_agent_cas.llm.domain.model.LlmProviderException;
import com.cas.contact_agent_cas.llm.domain.model.LlmResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class LlmGatewayService {

    private final LlmProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public LlmGatewayService(LlmProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(properties.timeoutSeconds()))
                .build();
    }

    public boolean isConfigured() {
        return properties.enabled()
                && "openai".equalsIgnoreCase(properties.provider())
                && StringUtils.hasText(properties.apiKey());
    }

    public LlmResponse generate(String instructions, String input) {
        if (!isConfigured()) {
            throw new LlmProviderException("LLM is not configured");
        }

        try {
            Map<String, Object> body = Map.of(
                    "model", properties.model(),
                    "instructions", instructions,
                    "input", List.of(Map.of(
                            "role", "user",
                            "content", List.of(Map.of(
                                    "type", "input_text",
                                    "text", input
                            ))
                    )),
                    "text", Map.of(
                            "format", Map.of("type", "json_object")
                    ),
                    "max_output_tokens", properties.maxOutputTokens(),
                    "store", false
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(properties.baseUrl() + "/responses"))
                    .timeout(Duration.ofSeconds(properties.timeoutSeconds()))
                    .header("Authorization", "Bearer " + properties.apiKey())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new LlmProviderException("LLM provider returned HTTP " + response.statusCode());
            }

            String outputText = extractOutputText(response.body());
            if (!StringUtils.hasText(outputText)) {
                throw new LlmProviderException("LLM provider returned empty output");
            }
            return new LlmResponse(outputText, response.body(), properties.model());
        } catch (LlmProviderException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new LlmProviderException("LLM provider call failed", exception);
        }
    }

    private String extractOutputText(String rawResponse) throws Exception {
        JsonNode root = objectMapper.readTree(rawResponse);
        JsonNode directOutputText = root.get("output_text");
        if (directOutputText != null && directOutputText.isTextual()) {
            return directOutputText.asText();
        }

        JsonNode output = root.path("output");
        if (output.isArray()) {
            for (JsonNode outputItem : output) {
                JsonNode content = outputItem.path("content");
                if (content.isArray()) {
                    for (JsonNode contentItem : content) {
                        if ("output_text".equals(contentItem.path("type").asText())) {
                            return contentItem.path("text").asText();
                        }
                    }
                }
            }
        }
        return null;
    }
}
