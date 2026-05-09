package com.cas.contact_agent_cas.conversation.dto;

import com.cas.contact_agent_cas.shared.MessageRole;
import java.time.Instant;
import java.util.UUID;

public record AgentMessageDto(
        UUID id,
        MessageRole role,
        String content,
        Instant createdAt
) {
}
