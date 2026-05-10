package com.cas.contact_agent_cas.lead.application.service;

import com.cas.contact_agent_cas.conversation.infrastructure.persistence.AgentConversation;
import com.cas.contact_agent_cas.conversation.infrastructure.persistence.AgentMessage;
import com.cas.contact_agent_cas.lead.api.dto.ContactLeadResponse;
import com.cas.contact_agent_cas.lead.api.dto.CaptureAgentContactRequest;
import com.cas.contact_agent_cas.lead.api.dto.CreateContactLeadRequest;
import com.cas.contact_agent_cas.lead.infrastructure.persistence.Lead;
import com.cas.contact_agent_cas.lead.infrastructure.persistence.LeadDiagnosis;
import com.cas.contact_agent_cas.lead.infrastructure.persistence.LeadDiagnosisRepository;
import com.cas.contact_agent_cas.lead.infrastructure.persistence.LeadRepository;
import com.cas.contact_agent_cas.notification.application.service.LeadNotificationService;
import com.cas.contact_agent_cas.conversation.domain.enums.AgentCategory;
import com.cas.contact_agent_cas.conversation.domain.enums.ConfidenceLevel;
import com.cas.contact_agent_cas.lead.domain.enums.LeadSource;
import com.cas.contact_agent_cas.lead.domain.enums.LeadStatus;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeadService {

    private static final String CONTACT_FORM_REPLY = "Recibimos tu solicitud. CAS podra contactarte para revisar tu proyecto.";

    private final LeadRepository leadRepository;
    private final LeadDiagnosisRepository leadDiagnosisRepository;
    private final LeadValidationService leadValidationService;
    private final LeadNotificationService notificationService;
    private final Clock clock;

    public LeadService(
            LeadRepository leadRepository,
            LeadDiagnosisRepository leadDiagnosisRepository,
            LeadValidationService leadValidationService,
            LeadNotificationService notificationService
    ) {
        this.leadRepository = leadRepository;
        this.leadDiagnosisRepository = leadDiagnosisRepository;
        this.leadValidationService = leadValidationService;
        this.notificationService = notificationService;
        this.clock = Clock.systemUTC();
    }

    @Transactional
    public ContactLeadResponse createFromContactForm(CreateContactLeadRequest request) {
        String normalizedPhone = leadValidationService.normalizePhone(request.phone());
        AgentCategory primaryCategory = mapServiceInterest(request.serviceInterest());
        Instant now = Instant.now(clock);

        Lead lead = new Lead();
        lead.setId(UUID.randomUUID());
        lead.setSource(LeadSource.CONTACT_FORM);
        lead.setStatus(LeadStatus.NEW);
        lead.setName(request.name().trim());
        lead.setCompany(request.company().trim());
        lead.setEmail(request.email().trim().toLowerCase());
        lead.setPhone(normalizedPhone);
        lead.setPreferredContactChannel(request.preferredContactChannel());
        lead.setPreferredContactTime(trimToNull(request.preferredContactTime()));
        lead.setProjectLocation(trimToNull(request.projectLocation()));
        lead.setCustomerType(trimToNull(request.customerType()));
        lead.setUrgency(request.urgency());
        lead.setDetectedService(trimToNull(request.serviceInterest()));
        lead.setPrimaryCategory(primaryCategory);
        lead.setInitialMessage(trimToNull(request.message()));
        lead.setPrivacyConsent(Boolean.TRUE.equals(request.privacyConsent()));
        lead.setCreatedAt(now);
        lead.setUpdatedAt(now);

        Lead savedLead = leadRepository.save(lead);
        if (notificationService.notifyNewLead(savedLead)) {
            savedLead.setNotifiedAt(Instant.now(clock));
            savedLead.setUpdatedAt(savedLead.getNotifiedAt());
            savedLead = leadRepository.save(savedLead);
        }
        notificationService.sendLeadConfirmation(savedLead);
        return new ContactLeadResponse(savedLead.getId(), savedLead.getStatus(), CONTACT_FORM_REPLY);
    }

    @Transactional
    public Lead createFromAgent(
            AgentConversation conversation,
            List<AgentMessage> messages,
            CaptureAgentContactRequest request
    ) {
        String normalizedPhone = leadValidationService.normalizePhone(request.phone());
        Instant now = Instant.now(clock);
        String initialMessage = firstUserMessage(messages);
        String summary = buildAgentSummary(conversation, messages);

        Lead lead = new Lead();
        lead.setId(UUID.randomUUID());
        lead.setSource(LeadSource.AGENT);
        lead.setConversationId(conversation.getId());
        lead.setStatus(LeadStatus.QUALIFIED_BY_AGENT);
        lead.setName(request.name().trim());
        lead.setCompany(request.company().trim());
        lead.setEmail(request.email().trim().toLowerCase());
        lead.setPhone(normalizedPhone);
        lead.setPreferredContactChannel(request.preferredContactChannel());
        lead.setPreferredContactTime(trimToNull(request.preferredContactTime()));
        lead.setProjectLocation(trimToNull(request.projectLocation()));
        lead.setCustomerType(trimToNull(request.customerType()));
        lead.setUrgency(request.urgency());
        lead.setDetectedService(suggestedService(conversation.getPrimaryCategory()));
        lead.setPrimaryCategory(conversation.getPrimaryCategory());
        lead.setSecondaryCategory(conversation.getSecondaryCategory());
        lead.setInitialMessage(initialMessage);
        lead.setSummary(summary);
        lead.setPrivacyConsent(Boolean.TRUE.equals(request.privacyConsent()));
        lead.setCreatedAt(now);
        lead.setUpdatedAt(now);

        Lead savedLead = leadRepository.save(lead);
        createDiagnosis(savedLead, conversation, summary, initialMessage, now);
        if (notificationService.notifyNewLead(savedLead)) {
            savedLead.setNotifiedAt(Instant.now(clock));
            savedLead.setUpdatedAt(savedLead.getNotifiedAt());
            savedLead = leadRepository.save(savedLead);
        }
        notificationService.sendLeadConfirmation(savedLead);
        return savedLead;
    }

    private AgentCategory mapServiceInterest(String serviceInterest) {
        if (serviceInterest == null) {
            return AgentCategory.UNCLEAR;
        }
        String normalized = serviceInterest.trim().toLowerCase();
        return switch (normalized) {
            case "telefonia ip y comunicaciones", "telefonía ip y comunicaciones" ->
                    AgentCategory.PHONE_COMMUNICATIONS;
            case "redes y cableado estructurado" -> AgentCategory.NETWORK_IMPROVEMENT;
            case "control de acceso y videovigilancia" -> AgentCategory.SECURITY_ACCESS_CCTV;
            case "proyecto integral" -> AgentCategory.INTEGRAL_PROJECT;
            case "no estoy seguro todavia", "no estoy seguro todavía" -> AgentCategory.UNCLEAR;
            default -> AgentCategory.UNCLEAR;
        };
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private void createDiagnosis(
            Lead lead,
            AgentConversation conversation,
            String summary,
            String initialMessage,
            Instant now
    ) {
        LeadDiagnosis diagnosis = new LeadDiagnosis();
        diagnosis.setId(UUID.randomUUID());
        diagnosis.setLead(lead);
        diagnosis.setConversationId(conversation.getId());
        diagnosis.setMainNeed(initialMessage == null ? "Solicitud generada desde agente CAS" : initialMessage);
        diagnosis.setContext(summary);
        diagnosis.setSuggestedService(suggestedService(conversation.getPrimaryCategory()));
        diagnosis.setRecommendedNextStep("Revision por especialista de CAS");
        diagnosis.setConfidence(conversation.getConfidence() == null ? ConfidenceLevel.LOW : conversation.getConfidence());
        diagnosis.setCreatedAt(now);
        leadDiagnosisRepository.save(diagnosis);
    }

    private String firstUserMessage(List<AgentMessage> messages) {
        return messages.stream()
                .filter(message -> message.getRole().name().equals("USER"))
                .map(AgentMessage::getContent)
                .findFirst()
                .orElse(null);
    }

    private String buildAgentSummary(AgentConversation conversation, List<AgentMessage> messages) {
        StringBuilder builder = new StringBuilder();
        builder.append("Resumen generado desde conversacion del agente CAS. ");
        builder.append("Categoria principal: ").append(value(conversation.getPrimaryCategory())).append(". ");
        builder.append("Categoria secundaria: ").append(value(conversation.getSecondaryCategory())).append(". ");
        builder.append("Intencion de lead: ").append(value(conversation.getLeadIntent())).append(". ");
        builder.append("Mensajes relevantes: ");
        messages.stream()
                .filter(message -> message.getRole().name().equals("USER"))
                .limit(4)
                .map(AgentMessage::getContent)
                .forEach(content -> builder.append("[").append(content).append("] "));
        return builder.toString().trim();
    }

    private String suggestedService(AgentCategory category) {
        if (category == null) {
            return null;
        }
        return switch (category) {
            case PHONE_COMMUNICATIONS -> "Telefonia IP y comunicaciones";
            case NETWORK_IMPROVEMENT, INFRASTRUCTURE_ORDER -> "Redes y cableado estructurado";
            case SECURITY_ACCESS_CCTV -> "Control de acceso y videovigilancia";
            case INTEGRAL_PROJECT -> "Proyecto integral";
            case UNCLEAR, OUT_OF_SCOPE -> null;
        };
    }

    private String value(Object value) {
        return value == null ? "-" : value.toString();
    }
}
