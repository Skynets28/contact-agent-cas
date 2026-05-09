package com.cas.contact_agent_cas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "agent.limits")
public record AgentLimitsProperties(
        int maxMessagesPerConversation,
        int closingThresholdMessages,
        int maxConversationsPerIpPerHour,
        int maxMessagesPerIpPerHour,
        int maxActiveConversationsPerSession,
        int conversationInactivityMinutes,
        int anonymousSessionHours
) {
}
