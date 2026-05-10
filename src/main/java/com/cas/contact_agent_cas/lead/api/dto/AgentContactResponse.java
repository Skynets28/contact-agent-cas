package com.cas.contact_agent_cas.lead.api.dto;

import com.cas.contact_agent_cas.conversation.domain.enums.ConversationState;
import com.cas.contact_agent_cas.lead.domain.enums.LeadStatus;
import java.util.UUID;

public record AgentContactResponse(
        UUID leadId,
        UUID conversationId,
        ConversationState state,
        LeadStatus leadStatus,
        String reply,
        boolean conversationClosed
) {
}
