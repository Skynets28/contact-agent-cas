package com.cas.contact_agent_cas.llm.domain.model;

public record LlmResponse(
        String content,
        String rawResponse,
        String modelName
) {
}
