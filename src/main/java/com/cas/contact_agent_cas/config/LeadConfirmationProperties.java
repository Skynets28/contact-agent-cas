package com.cas.contact_agent_cas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "notification.lead-confirmation")
public record LeadConfirmationProperties(
        boolean enabled,
        String from
) {
}
