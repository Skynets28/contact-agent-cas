package com.cas.contact_agent_cas.llm;

public record LlmResponse(
        String content,
        String rawResponse,
        String modelName
) {
}
