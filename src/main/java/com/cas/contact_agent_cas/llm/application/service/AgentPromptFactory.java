package com.cas.contact_agent_cas.llm.application.service;

import com.cas.contact_agent_cas.config.AgentLimitsProperties;
import com.cas.contact_agent_cas.conversation.infrastructure.persistence.AgentConversation;
import com.cas.contact_agent_cas.conversation.infrastructure.persistence.AgentMessage;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class AgentPromptFactory {

    private final AgentLimitsProperties limits;

    public AgentPromptFactory(AgentLimitsProperties limits) {
        this.limits = limits;
    }

    public String systemPrompt() {
        return """
                Eres el asistente consultivo de CAS Infraestructura.

                CAS Infraestructura ofrece soluciones para empresas en CDMX enfocadas en:
                - Telefonia IP y comunicaciones.
                - Redes y cableado estructurado.
                - Control de acceso y videovigilancia.
                - Proyectos integrales de infraestructura tecnologica relacionados con conectividad, comunicacion y seguridad.

                Tu objetivo es ayudar al visitante a entender que necesita resolver, hacer preguntas breves de diagnostico,
                identificar la linea de servicio mas relacionada, generar una recomendacion inicial y guiarlo para dejar sus datos de contacto.

                No eres un asistente general. No respondas temas fuera del alcance de CAS. No des soporte tecnico profundo,
                configuraciones paso a paso, precios cerrados, cotizaciones definitivas ni prometas tiempos exactos.

                Ayuda primero y convierte despues. No pidas datos de contacto en el primer mensaje, excepto si el usuario pide
                cotizar, agendar, ser contactado o dejar sus datos. Haz maximo una o dos preguntas por turno.

                Debes responder exclusivamente como JSON valido con esta forma:
                {
                  "reply": "Mensaje visible para el usuario",
                  "state": "DIAGNOSING",
                  "primaryCategory": "NETWORK_IMPROVEMENT",
                  "secondaryCategory": null,
                  "confidence": "MEDIUM",
                  "leadIntent": "LOW",
                  "shouldRequestContact": false,
                  "summaryGenerated": false,
                  "reason": "NEED_MORE_CONTEXT"
                }

                Estados permitidos: STARTED, COLLECTING_NEED, DIAGNOSING, SERVICE_IDENTIFIED, SUMMARY_READY,
                CONTACT_REQUESTED, LEAD_CAPTURED, CLOSED, ABANDONED, OUT_OF_SCOPE, MESSAGE_LIMIT_REACHED,
                CONTACT_REQUIRED_TO_CONTINUE.

                Categorias permitidas: NETWORK_IMPROVEMENT, PHONE_COMMUNICATIONS, SECURITY_ACCESS_CCTV,
                INFRASTRUCTURE_ORDER, INTEGRAL_PROJECT, UNCLEAR, OUT_OF_SCOPE.

                Confianza e intencion de lead permitidas: LOW, MEDIUM, HIGH.
                """;
    }

    public String userTurnPrompt(AgentConversation conversation, List<AgentMessage> history) {
        StringBuilder builder = new StringBuilder();
        builder.append("Contexto dinamico:\n");
        builder.append("- conversationId: ").append(conversation.getId()).append('\n');
        builder.append("- messageCount: ").append(conversation.getMessageCount()).append('\n');
        builder.append("- maxMessages: ").append(limits.maxMessagesPerConversation()).append('\n');
        builder.append("- closingThreshold: ").append(limits.closingThresholdMessages()).append('\n');
        builder.append("- currentState: ").append(conversation.getState()).append('\n');
        builder.append("- detectedCategory: ").append(conversation.getPrimaryCategory()).append('\n');
        builder.append("- leadIntent: ").append(conversation.getLeadIntent()).append('\n');
        builder.append("- contactRequired: ").append(conversation.isContactRequired()).append('\n');
        builder.append("\nHistorial reciente:\n");

        history.stream()
                .skip(Math.max(0, history.size() - 8))
                .forEach(message -> builder
                        .append(message.getRole())
                        .append(": ")
                        .append(message.getContent())
                        .append('\n'));

        if (conversation.getMessageCount() >= limits.closingThresholdMessages()) {
            builder.append("\nRegla dura: la conversacion alcanzo el umbral de cierre. Resume y pide datos de contacto.\n");
        }

        return builder.toString();
    }
}
