package com.cas.contact_agent_cas.llm.domain.model;

import com.cas.contact_agent_cas.conversation.domain.enums.AgentCategory;
import com.cas.contact_agent_cas.conversation.domain.enums.ConfidenceLevel;
import com.cas.contact_agent_cas.conversation.domain.enums.ConversationState;
import com.cas.contact_agent_cas.conversation.domain.enums.LeadIntent;

public record AgentTurnResult(
        String reply,
        ConversationState state,
        AgentCategory primaryCategory,
        AgentCategory secondaryCategory,
        ConfidenceLevel confidence,
        LeadIntent leadIntent,
        boolean shouldRequestContact,
        boolean summaryGenerated,
        String rawModelResponse,
        String modelName
) {
}
