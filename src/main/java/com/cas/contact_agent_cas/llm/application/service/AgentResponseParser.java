package com.cas.contact_agent_cas.llm.application.service;

import com.cas.contact_agent_cas.conversation.domain.enums.AgentCategory;
import com.cas.contact_agent_cas.conversation.domain.enums.ConfidenceLevel;
import com.cas.contact_agent_cas.conversation.domain.enums.ConversationState;
import com.cas.contact_agent_cas.conversation.domain.enums.LeadIntent;
import com.cas.contact_agent_cas.llm.domain.model.AgentTurnResult;
import com.cas.contact_agent_cas.llm.domain.model.LlmInvalidResponseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class AgentResponseParser {

    private final ObjectMapper objectMapper;

    public AgentResponseParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public AgentTurnResult parse(String content, String rawModelResponse, String modelName) {
        try {
            JsonNode root = objectMapper.readTree(content);
            String reply = text(root, "reply");
            if (reply == null || reply.isBlank()) {
                throw new IllegalArgumentException("Missing reply");
            }
            return new AgentTurnResult(
                    reply,
                    enumValue(root, "state", ConversationState.class, ConversationState.DIAGNOSING),
                    enumValue(root, "primaryCategory", AgentCategory.class, AgentCategory.UNCLEAR),
                    enumValue(root, "secondaryCategory", AgentCategory.class, null),
                    enumValue(root, "confidence", ConfidenceLevel.class, ConfidenceLevel.LOW),
                    enumValue(root, "leadIntent", LeadIntent.class, LeadIntent.LOW),
                    root.path("shouldRequestContact").asBoolean(false),
                    root.path("summaryGenerated").asBoolean(false),
                    rawModelResponse,
                    modelName
            );
        } catch (Exception exception) {
            throw new LlmInvalidResponseException("LLM returned invalid agent JSON", exception);
        }
    }

    private String text(JsonNode root, String fieldName) {
        JsonNode value = root.get(fieldName);
        if (value == null || value.isNull()) {
            return null;
        }
        return value.asText();
    }

    private <T extends Enum<T>> T enumValue(JsonNode root, String fieldName, Class<T> enumType, T fallback) {
        String value = text(root, fieldName);
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Enum.valueOf(enumType, value);
        } catch (IllegalArgumentException exception) {
            return fallback;
        }
    }
}
