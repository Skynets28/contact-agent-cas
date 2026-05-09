package com.cas.contact_agent_cas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "agent.privacy")
public record AgentPrivacyProperties(
        String ipHashSalt
) {
}
