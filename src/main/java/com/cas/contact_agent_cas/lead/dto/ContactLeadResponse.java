package com.cas.contact_agent_cas.lead.dto;

import com.cas.contact_agent_cas.shared.LeadStatus;
import java.util.UUID;

public record ContactLeadResponse(
        UUID leadId,
        LeadStatus status,
        String reply
) {
}
