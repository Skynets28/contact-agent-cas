package com.cas.contact_agent_cas.conversation.infrastructure.persistence;

import com.cas.contact_agent_cas.conversation.domain.enums.AgentCategory;
import com.cas.contact_agent_cas.conversation.domain.enums.ConfidenceLevel;
import com.cas.contact_agent_cas.conversation.domain.enums.ConversationState;
import com.cas.contact_agent_cas.conversation.domain.enums.LeadIntent;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "agent_conversations")
public class AgentConversation {

    @Id
    private UUID id;

    @Column(name = "session_id", nullable = false, length = 120)
    private String sessionId;

    @Column(name = "ip_hash", length = 128)
    private String ipHash;

    @Column(name = "user_agent_hash", length = 128)
    private String userAgentHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ConversationState state;

    @Enumerated(EnumType.STRING)
    @Column(name = "primary_category", length = 80)
    private AgentCategory primaryCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "secondary_category", length = 80)
    private AgentCategory secondaryCategory;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ConfidenceLevel confidence;

    @Enumerated(EnumType.STRING)
    @Column(name = "lead_intent", length = 20)
    private LeadIntent leadIntent;

    @Column(name = "message_count", nullable = false)
    private int messageCount;

    @Column(name = "limit_warning_sent", nullable = false)
    private boolean limitWarningSent;

    @Column(name = "contact_required", nullable = false)
    private boolean contactRequired;

    @Column(name = "summary_generated", nullable = false)
    private boolean summaryGenerated;

    @Column(name = "lead_id")
    private UUID leadId;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "last_message_at", nullable = false)
    private Instant lastMessageAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public AgentConversation() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getIpHash() {
        return ipHash;
    }

    public void setIpHash(String ipHash) {
        this.ipHash = ipHash;
    }

    public String getUserAgentHash() {
        return userAgentHash;
    }

    public void setUserAgentHash(String userAgentHash) {
        this.userAgentHash = userAgentHash;
    }

    public ConversationState getState() {
        return state;
    }

    public void setState(ConversationState state) {
        this.state = state;
    }

    public AgentCategory getPrimaryCategory() {
        return primaryCategory;
    }

    public void setPrimaryCategory(AgentCategory primaryCategory) {
        this.primaryCategory = primaryCategory;
    }

    public AgentCategory getSecondaryCategory() {
        return secondaryCategory;
    }

    public void setSecondaryCategory(AgentCategory secondaryCategory) {
        this.secondaryCategory = secondaryCategory;
    }

    public ConfidenceLevel getConfidence() {
        return confidence;
    }

    public void setConfidence(ConfidenceLevel confidence) {
        this.confidence = confidence;
    }

    public LeadIntent getLeadIntent() {
        return leadIntent;
    }

    public void setLeadIntent(LeadIntent leadIntent) {
        this.leadIntent = leadIntent;
    }

    public int getMessageCount() {
        return messageCount;
    }

    public void setMessageCount(int messageCount) {
        this.messageCount = messageCount;
    }

    public boolean isLimitWarningSent() {
        return limitWarningSent;
    }

    public void setLimitWarningSent(boolean limitWarningSent) {
        this.limitWarningSent = limitWarningSent;
    }

    public boolean isContactRequired() {
        return contactRequired;
    }

    public void setContactRequired(boolean contactRequired) {
        this.contactRequired = contactRequired;
    }

    public boolean isSummaryGenerated() {
        return summaryGenerated;
    }

    public void setSummaryGenerated(boolean summaryGenerated) {
        this.summaryGenerated = summaryGenerated;
    }

    public UUID getLeadId() {
        return leadId;
    }

    public void setLeadId(UUID leadId) {
        this.leadId = leadId;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getLastMessageAt() {
        return lastMessageAt;
    }

    public void setLastMessageAt(Instant lastMessageAt) {
        this.lastMessageAt = lastMessageAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
