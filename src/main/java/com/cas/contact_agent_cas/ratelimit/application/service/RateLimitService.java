package com.cas.contact_agent_cas.ratelimit.application.service;

import com.cas.contact_agent_cas.config.AgentLimitsProperties;
import com.cas.contact_agent_cas.conversation.infrastructure.persistence.AgentConversationRepository;
import com.cas.contact_agent_cas.conversation.infrastructure.persistence.AgentMessageRepository;
import com.cas.contact_agent_cas.conversation.application.service.ConversationService;
import com.cas.contact_agent_cas.conversation.domain.enums.ConversationState;
import com.cas.contact_agent_cas.shared.error.ApiException;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class RateLimitService {

    private final AgentConversationRepository conversationRepository;
    private final AgentMessageRepository messageRepository;
    private final AgentLimitsProperties limits;
    private final Clock clock;

    public RateLimitService(
            AgentConversationRepository conversationRepository,
            AgentMessageRepository messageRepository,
            AgentLimitsProperties limits
    ) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.limits = limits;
        this.clock = Clock.systemUTC();
    }

    public void validateCanCreateConversation(String sessionId, String ipHash) {
        Instant now = Instant.now(clock);
        long activeConversations = conversationRepository.countBySessionIdAndStateInAndExpiresAtAfter(
                sessionId,
                activeStates(),
                now
        );
        if (activeConversations >= limits.maxActiveConversationsPerSession()) {
            throw new ApiException(
                    "ACTIVE_CONVERSATION_EXISTS",
                    "Ya existe una conversacion activa para esta sesion.",
                    HttpStatus.CONFLICT
            );
        }

        Instant oneHourAgo = now.minus(1, ChronoUnit.HOURS);
        long conversationsByIp = conversationRepository.countByIpHashAndCreatedAtAfter(ipHash, oneHourAgo);
        if (conversationsByIp >= limits.maxConversationsPerIpPerHour()) {
            throw new ApiException(
                    "RATE_LIMIT_REACHED",
                    "Alcanzaste el limite temporal de uso del asistente.",
                    HttpStatus.TOO_MANY_REQUESTS
            );
        }
    }

    public void validateCanSendMessage(String ipHash) {
        Instant oneHourAgo = Instant.now(clock).minus(1, ChronoUnit.HOURS);
        long messagesByIp = messageRepository.countByConversationIpHashAndCreatedAtAfter(ipHash, oneHourAgo);
        if (messagesByIp >= limits.maxMessagesPerIpPerHour()) {
            throw new ApiException(
                    "RATE_LIMIT_REACHED",
                    "Alcanzaste el limite temporal de mensajes del asistente.",
                    HttpStatus.TOO_MANY_REQUESTS
            );
        }
    }

    private Collection<ConversationState> activeStates() {
        return ConversationService.activeStates();
    }
}
