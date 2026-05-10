package com.cas.contact_agent_cas.lead.api.dto;

import com.cas.contact_agent_cas.lead.domain.enums.PreferredContactChannel;
import com.cas.contact_agent_cas.lead.domain.enums.UrgencyLevel;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateContactLeadRequest(
        @NotBlank @Size(max = 160) String name,
        @NotBlank @Size(max = 180) String company,
        @NotBlank @Email @Size(max = 180) String email,
        @NotBlank @Size(max = 50) String phone,
        @Size(max = 120) String serviceInterest,
        @Size(max = 1000) String message,
        PreferredContactChannel preferredContactChannel,
        @Size(max = 120) String preferredContactTime,
        @Size(max = 180) String projectLocation,
        @Size(max = 80) String customerType,
        UrgencyLevel urgency,
        @AssertTrue Boolean privacyConsent
) {
}
