package com.cas.contact_agent_cas.lead.infrastructure.persistence;

import com.cas.contact_agent_cas.conversation.domain.enums.ConfidenceLevel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "lead_diagnoses")
public class LeadDiagnosis {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lead_id", nullable = false)
    private Lead lead;

    @Column(name = "conversation_id")
    private UUID conversationId;

    @Column(name = "main_need", nullable = false, columnDefinition = "text")
    private String mainNeed;

    @Column(columnDefinition = "text")
    private String context;

    @Column(name = "suggested_service", length = 160)
    private String suggestedService;

    @Column(name = "recommended_next_step", columnDefinition = "text")
    private String recommendedNextStep;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "detected_pain_points", columnDefinition = "jsonb")
    private String detectedPainPoints;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "detected_requirements", columnDefinition = "jsonb")
    private String detectedRequirements;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "missing_information", columnDefinition = "jsonb")
    private String missingInformation;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ConfidenceLevel confidence;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public LeadDiagnosis() {
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setLead(Lead lead) {
        this.lead = lead;
    }

    public void setConversationId(UUID conversationId) {
        this.conversationId = conversationId;
    }

    public void setMainNeed(String mainNeed) {
        this.mainNeed = mainNeed;
    }

    public void setContext(String context) {
        this.context = context;
    }

    public void setSuggestedService(String suggestedService) {
        this.suggestedService = suggestedService;
    }

    public void setRecommendedNextStep(String recommendedNextStep) {
        this.recommendedNextStep = recommendedNextStep;
    }

    public void setConfidence(ConfidenceLevel confidence) {
        this.confidence = confidence;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
