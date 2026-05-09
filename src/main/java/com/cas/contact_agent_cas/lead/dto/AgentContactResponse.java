package com.cas.contact_agent_cas.lead.dto;

import com.cas.contact_agent_cas.shared.ConversationState;
import com.cas.contact_agent_cas.shared.LeadStatus;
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
