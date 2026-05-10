package com.cas.contact_agent_cas.conversation.application.service;

import com.cas.contact_agent_cas.config.AgentLimitsProperties;
import com.cas.contact_agent_cas.conversation.api.dto.ConversationResponse;
import com.cas.contact_agent_cas.lead.infrastructure.persistence.Lead;
import com.cas.contact_agent_cas.lead.application.service.LeadService;
import com.cas.contact_agent_cas.lead.api.dto.AgentContactResponse;
import com.cas.contact_agent_cas.lead.api.dto.CaptureAgentContactRequest;
import com.cas.contact_agent_cas.llm.application.service.AgentOrchestratorService;
import com.cas.contact_agent_cas.llm.domain.model.AgentTurnResult;
import com.cas.contact_agent_cas.ratelimit.application.service.RateLimitService;
import com.cas.contact_agent_cas.conversation.domain.enums.ConversationState;
import com.cas.contact_agent_cas.conversation.infrastructure.persistence.AgentConversation;
import com.cas.contact_agent_cas.conversation.infrastructure.persistence.AgentConversationRepository;
import com.cas.contact_agent_cas.conversation.infrastructure.persistence.AgentMessage;
import com.cas.contact_agent_cas.shared.error.ApiException;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConversationService {

    public static final String INITIAL_MESSAGE = "Hola, soy el asistente de CAS. Cuentame que necesitas resolver "
            + "en tu red, comunicaciones o seguridad, y te ayudo a identificar la solucion mas adecuada.";

    private final AgentConversationRepository conversationRepository;
    private final MessageService messageService;
    private final RateLimitService rateLimitService;
    private final ConversationMapper conversationMapper;
    private final AgentOrchestratorService agentOrchestratorService;
    private final LeadService leadService;
    private final AgentLimitsProperties limits;
    private final Clock clock;

    public ConversationService(
            AgentConversationRepository conversationRepository,
            MessageService messageService,
            RateLimitService rateLimitService,
            ConversationMapper conversationMapper,
            AgentOrchestratorService agentOrchestratorService,
            LeadService leadService,
            AgentLimitsProperties limits
    ) {
        this.conversationRepository = conversationRepository;
        this.messageService = messageService;
        this.rateLimitService = rateLimitService;
        this.conversationMapper = conversationMapper;
        this.agentOrchestratorService = agentOrchestratorService;
        this.leadService = leadService;
        this.limits = limits;
        this.clock = Clock.systemUTC();
    }

    public static Collection<ConversationState> activeStates() {
        return List.of(
                ConversationState.STARTED,
                ConversationState.COLLECTING_NEED,
                ConversationState.DIAGNOSING,
                ConversationState.SERVICE_IDENTIFIED,
                ConversationState.SUMMARY_READY,
                ConversationState.CONTACT_REQUESTED,
                ConversationState.CONTACT_REQUIRED_TO_CONTINUE
        );
    }

    @Transactional
    public ConversationResponse createConversation(String sessionId, String ipHash, String userAgentHash) {
        rateLimitService.validateCanCreateConversation(sessionId, ipHash);

        Instant now = Instant.now(clock);
        AgentConversation conversation = new AgentConversation();
        conversation.setId(UUID.randomUUID());
        conversation.setSessionId(sessionId);
        conversation.setIpHash(ipHash);
        conversation.setUserAgentHash(userAgentHash);
        conversation.setState(ConversationState.COLLECTING_NEED);
        conversation.setMessageCount(1);
        conversation.setLimitWarningSent(false);
        conversation.setContactRequired(false);
        conversation.setSummaryGenerated(false);
        conversation.setStartedAt(now);
        conversation.setLastMessageAt(now);
        conversation.setExpiresAt(now.plus(limits.conversationInactivityMinutes(), ChronoUnit.MINUTES));
        conversation.setCreatedAt(now);
        conversation.setUpdatedAt(now);

        AgentConversation savedConversation = conversationRepository.save(conversation);
        AgentMessage initialMessage = messageService.saveAssistantMessage(
                savedConversation,
                INITIAL_MESSAGE,
                savedConversation.getState(),
                now
        );

        return conversationMapper.toResponse(savedConversation, INITIAL_MESSAGE, List.of(initialMessage));
    }

    @Transactional
    public ConversationResponse getConversation(UUID conversationId, String sessionId) {
        AgentConversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ApiException(
                        "CONVERSATION_NOT_FOUND",
                        "No se encontro la conversacion.",
                        HttpStatus.NOT_FOUND
                ));
        validateSession(conversation, sessionId);

        if (isExpired(conversation)) {
            expireConversation(conversation);
        }

        List<AgentMessage> messages = messageService.findMessages(conversation.getId());
        String visibleMessage = messages.isEmpty() ? null : messages.getLast().getContent();
        return conversationMapper.toResponse(conversation, visibleMessage, messages);
    }

    @Transactional
    public ConversationResponse sendMessage(UUID conversationId, String sessionId, String userMessage, String ipHash) {
        AgentConversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ApiException(
                        "CONVERSATION_NOT_FOUND",
                        "No se encontro la conversacion.",
                        HttpStatus.NOT_FOUND
                ));
        validateSession(conversation, sessionId);
        validateOpenConversation(conversation);

        if (isExpired(conversation)) {
            expireConversation(conversation);
            throw new ApiException(
                    "CONVERSATION_EXPIRED",
                    "Esta conversacion expiro por inactividad.",
                    HttpStatus.GONE
            );
        }

        rateLimitService.validateCanSendMessage(ipHash);
        if (conversation.getMessageCount() >= limits.maxMessagesPerConversation() - 1) {
            markMessageLimitReached(conversation);
            throw new ApiException(
                    "MESSAGE_LIMIT_REACHED",
                    "Para continuar ya es necesario que un especialista revise tu caso directamente.",
                    HttpStatus.TOO_MANY_REQUESTS
            );
        }

        Instant now = Instant.now(clock);
        messageService.saveUserMessage(conversation, userMessage.trim(), conversation.getState(), now);
        conversation.setMessageCount(conversation.getMessageCount() + 1);

        List<AgentMessage> history = messageService.findMessages(conversation.getId());
        AgentTurnResult turnResult = agentOrchestratorService.generateTurn(conversation, history, userMessage);
        applyTurnResult(conversation, turnResult);
        conversation.setLastMessageAt(now);
        conversation.setExpiresAt(now.plus(limits.conversationInactivityMinutes(), ChronoUnit.MINUTES));
        conversation.setUpdatedAt(now);
        conversation.setMessageCount(conversation.getMessageCount() + 1);

        AgentConversation savedConversation = conversationRepository.save(conversation);
        AgentMessage assistantMessage = messageService.saveAssistantMessage(savedConversation, turnResult, now);
        List<AgentMessage> messages = messageService.findMessages(savedConversation.getId());
        if (messages.isEmpty()) {
            messages = List.of(assistantMessage);
        }
        return conversationMapper.toResponse(savedConversation, turnResult.reply(), messages);
    }

    @Transactional
    public AgentContactResponse captureContact(UUID conversationId, CaptureAgentContactRequest request) {
        AgentConversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ApiException(
                        "CONVERSATION_NOT_FOUND",
                        "No se encontro la conversacion.",
                        HttpStatus.NOT_FOUND
                ));
        validateSession(conversation, request.sessionId());
        validateOpenConversation(conversation);

        if (isExpired(conversation)) {
            expireConversation(conversation);
            throw new ApiException(
                    "CONVERSATION_EXPIRED",
                    "Esta conversacion expiro por inactividad.",
                    HttpStatus.GONE
            );
        }

        if (conversation.getLeadId() != null) {
            throw new ApiException(
                    "LEAD_ALREADY_CREATED",
                    "Esta conversacion ya tiene un lead asociado.",
                    HttpStatus.CONFLICT
            );
        }

        List<AgentMessage> messages = messageService.findMessages(conversation.getId());
        Lead lead = leadService.createFromAgent(conversation, messages, request);

        Instant now = Instant.now(clock);
        conversation.setLeadId(lead.getId());
        conversation.setState(ConversationState.LEAD_CAPTURED);
        conversation.setContactRequired(false);
        conversation.setClosedAt(now);
        conversation.setUpdatedAt(now);
        conversationRepository.save(conversation);

        return new AgentContactResponse(
                lead.getId(),
                conversation.getId(),
                conversation.getState(),
                lead.getStatus(),
                "Listo, registre tu solicitud. CAS podra revisar el resumen del caso y contactarte para continuar con el diagnostico.",
                true
        );
    }

    private void validateSession(AgentConversation conversation, String sessionId) {
        if (!conversation.getSessionId().equals(sessionId)) {
            throw new ApiException(
                    "SESSION_MISMATCH",
                    "La sesion no corresponde a esta conversacion.",
                    HttpStatus.FORBIDDEN
            );
        }
    }

    private void validateOpenConversation(AgentConversation conversation) {
        if (conversation.getClosedAt() != null || !activeStates().contains(conversation.getState())) {
            throw new ApiException(
                    "CONVERSATION_CLOSED",
                    "Esta conversacion ya esta cerrada.",
                    HttpStatus.CONFLICT
            );
        }
    }

    private boolean isExpired(AgentConversation conversation) {
        return conversation.getClosedAt() == null && conversation.getExpiresAt().isBefore(Instant.now(clock));
    }

    private void expireConversation(AgentConversation conversation) {
        Instant now = Instant.now(clock);
        conversation.setState(ConversationState.CONVERSATION_EXPIRED);
        conversation.setClosedAt(now);
        conversation.setUpdatedAt(now);
        conversationRepository.save(conversation);
    }

    private void markMessageLimitReached(AgentConversation conversation) {
        Instant now = Instant.now(clock);
        conversation.setState(ConversationState.MESSAGE_LIMIT_REACHED);
        conversation.setContactRequired(true);
        conversation.setClosedAt(now);
        conversation.setUpdatedAt(now);
        conversationRepository.save(conversation);
    }

    private void applyTurnResult(AgentConversation conversation, AgentTurnResult result) {
        ConversationState nextState = result.state();
        if (conversation.getMessageCount() >= limits.closingThresholdMessages()) {
            nextState = ConversationState.CONTACT_REQUESTED;
            conversation.setLimitWarningSent(true);
            conversation.setContactRequired(true);
            conversation.setSummaryGenerated(true);
        }
        conversation.setState(nextState);
        conversation.setPrimaryCategory(result.primaryCategory());
        conversation.setSecondaryCategory(result.secondaryCategory());
        conversation.setConfidence(result.confidence());
        conversation.setLeadIntent(result.leadIntent());
        conversation.setContactRequired(conversation.isContactRequired() || result.shouldRequestContact());
        conversation.setSummaryGenerated(conversation.isSummaryGenerated() || result.summaryGenerated());
    }
}
