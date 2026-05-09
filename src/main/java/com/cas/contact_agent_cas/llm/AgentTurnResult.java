package com.cas.contact_agent_cas.llm;

import com.cas.contact_agent_cas.shared.AgentCategory;
import com.cas.contact_agent_cas.shared.ConfidenceLevel;
import com.cas.contact_agent_cas.shared.ConversationState;
import com.cas.contact_agent_cas.shared.LeadIntent;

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
