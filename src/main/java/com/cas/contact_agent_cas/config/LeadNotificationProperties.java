package com.cas.contact_agent_cas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "notification.leads")
public record LeadNotificationProperties(
        boolean enabled,
        String from,
        String to
) {
}
