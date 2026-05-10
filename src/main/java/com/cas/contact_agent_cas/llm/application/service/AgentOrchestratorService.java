package com.cas.contact_agent_cas.llm.application.service;

import com.cas.contact_agent_cas.config.AgentLimitsProperties;
import com.cas.contact_agent_cas.conversation.infrastructure.persistence.AgentConversation;
import com.cas.contact_agent_cas.conversation.infrastructure.persistence.AgentMessage;
import com.cas.contact_agent_cas.conversation.domain.enums.AgentCategory;
import com.cas.contact_agent_cas.conversation.domain.enums.ConfidenceLevel;
import com.cas.contact_agent_cas.conversation.domain.enums.ConversationState;
import com.cas.contact_agent_cas.conversation.domain.enums.LeadIntent;
import com.cas.contact_agent_cas.llm.domain.model.AgentTurnResult;
import com.cas.contact_agent_cas.llm.domain.model.LlmResponse;
import com.cas.contact_agent_cas.llm.infrastructure.client.LlmGatewayService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AgentOrchestratorService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AgentOrchestratorService.class);

    private final AgentPromptFactory promptFactory;
    private final LlmGatewayService llmGatewayService;
    private final AgentResponseParser responseParser;
    private final AgentLimitsProperties limits;

    public AgentOrchestratorService(
            AgentPromptFactory promptFactory,
            LlmGatewayService llmGatewayService,
            AgentResponseParser responseParser,
            AgentLimitsProperties limits
    ) {
        this.promptFactory = promptFactory;
        this.llmGatewayService = llmGatewayService;
        this.responseParser = responseParser;
        this.limits = limits;
    }

    public AgentTurnResult generateTurn(AgentConversation conversation, List<AgentMessage> history, String userMessage) {
        if (llmGatewayService.isConfigured()) {
            try {
                LlmResponse response = llmGatewayService.generate(
                        promptFactory.systemPrompt(),
                        promptFactory.userTurnPrompt(conversation, history)
                );
                return responseParser.parse(response.content(), response.rawResponse(), response.modelName());
            } catch (RuntimeException exception) {
                LOGGER.warn("Falling back to deterministic agent response for conversation {}", conversation.getId(), exception);
            }
        }
        return fallbackTurn(conversation, userMessage);
    }

    private AgentTurnResult fallbackTurn(AgentConversation conversation, String userMessage) {
        boolean closing = conversation.getMessageCount() >= limits.closingThresholdMessages();
        String normalized = userMessage.toLowerCase();

        if (closing) {
            return result(
                    "Ya tengo suficiente contexto para orientar tu caso. Para no alargar la conversacion, "
                            + "puedo generar un resumen y pedir que un especialista de CAS lo revise contigo. "
                            + "Me compartes tu nombre, empresa, telefono y correo?",
                    ConversationState.CONTACT_REQUESTED,
                    conversation.getPrimaryCategory(),
                    LeadIntent.HIGH,
                    true,
                    true
            );
        }
        if (normalized.contains("precio") || normalized.contains("cotizacion") || normalized.contains("cotizaci")) {
            return result(
                    "El costo depende del alcance tecnico, condiciones actuales, cantidad de puntos, equipos "
                            + "requeridos y caracteristicas del proyecto. Para orientarte mejor, dime si es para oficina, "
                            + "escuela, PyME o corporativo, y que necesitas instalar o mejorar.",
                    ConversationState.DIAGNOSING,
                    detectCategory(userMessage),
                    LeadIntent.MEDIUM,
                    true,
                    false
            );
        }
        if (normalized.contains("contact") || normalized.contains("cotizar") || normalized.contains("llamada")) {
            return result(
                    "Claro. Para que CAS pueda contactarte, comparteme tu nombre, empresa, telefono, correo "
                            + "y una breve descripcion de lo que necesitas resolver.",
                    ConversationState.CONTACT_REQUESTED,
                    detectCategory(userMessage),
                    LeadIntent.HIGH,
                    true,
                    false
            );
        }
        return result(
                "Entiendo. Para orientarte mejor, dime si es para una oficina, escuela, PyME o corporativo, "
                        + "y que tan urgente es resolverlo.",
                nextState(conversation),
                detectCategory(userMessage),
                LeadIntent.LOW,
                false,
                false
        );
    }

    private AgentTurnResult result(
            String reply,
            ConversationState state,
            AgentCategory category,
            LeadIntent leadIntent,
            boolean shouldRequestContact,
            boolean summaryGenerated
    ) {
        return new AgentTurnResult(
                reply,
                state,
                category == null ? AgentCategory.UNCLEAR : category,
                null,
                ConfidenceLevel.LOW,
                leadIntent,
                shouldRequestContact,
                summaryGenerated,
                null,
                null
        );
    }

    private ConversationState nextState(AgentConversation conversation) {
        return switch (conversation.getState()) {
            case COLLECTING_NEED, STARTED -> ConversationState.DIAGNOSING;
            case DIAGNOSING -> ConversationState.SERVICE_IDENTIFIED;
            default -> conversation.getState();
        };
    }

    private AgentCategory detectCategory(String message) {
        String normalized = message.toLowerCase();
        if (normalized.contains("wifi") || normalized.contains("red") || normalized.contains("internet")
                || normalized.contains("cableado")) {
            return AgentCategory.NETWORK_IMPROVEMENT;
        }
        if (normalized.contains("telefono") || normalized.contains("telefonia") || normalized.contains("conmutador")
                || normalized.contains("extension")) {
            return AgentCategory.PHONE_COMMUNICATIONS;
        }
        if (normalized.contains("camara") || normalized.contains("cctv") || normalized.contains("acceso")
                || normalized.contains("seguridad")) {
            return AgentCategory.SECURITY_ACCESS_CCTV;
        }
        if (normalized.contains("rack") || normalized.contains("orden") || normalized.contains("etiquet")) {
            return AgentCategory.INFRASTRUCTURE_ORDER;
        }
        if (normalized.contains("oficina nueva") || normalized.contains("remodelacion")
                || normalized.contains("proyecto integral")) {
            return AgentCategory.INTEGRAL_PROJECT;
        }
        return AgentCategory.UNCLEAR;
    }
}
