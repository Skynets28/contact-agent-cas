package com.cas.contact_agent_cas.conversation.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendAgentMessageRequest(
        @NotBlank @Size(max = 120) String sessionId,
        @NotBlank @Size(max = 1000) String message
) {
}
