package com.cas.contact_agent_cas.lead.api.dto;

import com.cas.contact_agent_cas.lead.domain.enums.LeadStatus;
import java.util.UUID;

public record ContactLeadResponse(
        UUID leadId,
        LeadStatus status,
        String reply
) {
}
