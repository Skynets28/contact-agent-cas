package com.cas.contact_agent_cas.conversation.dto;

import com.cas.contact_agent_cas.shared.AgentCategory;
import com.cas.contact_agent_cas.shared.ConversationState;
import com.cas.contact_agent_cas.shared.LeadIntent;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ConversationResponse(
        UUID conversationId,
        ConversationState state,
        AgentCategory primaryCategory,
        AgentCategory secondaryCategory,
        LeadIntent leadIntent,
        String message,
        int messageCount,
        Instant expiresAt,
        boolean conversationClosed,
        boolean contactRequired,
        boolean summaryGenerated,
        List<AgentMessageDto> messages
) {
}
