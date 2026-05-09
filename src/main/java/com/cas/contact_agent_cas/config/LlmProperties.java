package com.cas.contact_agent_cas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "llm")
public record LlmProperties(
        boolean enabled,
        String provider,
        String baseUrl,
        String model,
        String apiKey,
        int timeoutSeconds,
        int maxOutputTokens
) {
}
